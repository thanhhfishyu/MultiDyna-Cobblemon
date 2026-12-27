// MultiDyna - Copyright (c) 2026 FishyuMC - MIT License
// Runtime patch for the Showdown simulator used by Cobblemon.
// Lifts the "one Dynamax per battle" rule. Applied once per JS context.
(function () {
  const g = globalThis;
  const state = g.__multiDyna || (g.__multiDyna = {
    patched: false,
    players: new Set(),
    config: { enabled: true, maxPerBattle: 6, sameTurn: true, oncePerPokemon: true, playersOnly: true }
  });

  g.__multiDynaSetConfig = function (json) {
    state.config = Object.assign({}, state.config, JSON.parse(json));
  };
  g.__multiDynaAddPlayer = function (uuid) {
    state.players.add(String(uuid));
  };

  if (state.patched) return "already-patched";

  const Battle = require("./sim/battle").Battle;
  const Pokemon = require("./sim/pokemon").Pokemon;
  const Side = require("./sim/side").Side;

  function applies(side) {
    const c = state.config;
    if (!c.enabled || !side) return false;
    return !c.playersOnly || state.players.has(String(side.name));
  }

  function limit() {
    const max = Number(state.config.maxPerBattle);
    return !max || max <= 0 ? Infinity : max;
  }

  function used(side) {
    return side.multiDynaUsed || 0;
  }

  // The base game asks "has this side used Dynamax?". Answer "has it reached the limit?" instead and
  // leave every other condition (generation, multi battle turn order, Terastallization) to the original.
  const originalCanDynamaxNow = Side.prototype.canDynamaxNow;
  Side.prototype.canDynamaxNow = function () {
    if (!applies(this)) return originalCanDynamaxNow.apply(this, arguments);
    const previous = this.dynamaxUsed;
    this.dynamaxUsed = used(this) >= limit();
    try {
      return originalCanDynamaxNow.apply(this, arguments);
    } finally {
      this.dynamaxUsed = previous;
    }
  };

  const originalGetDynamaxRequest = Pokemon.prototype.getDynamaxRequest;
  Pokemon.prototype.getDynamaxRequest = function (skipChecks) {
    if (!skipChecks && applies(this.side)) {
      if (this.volatiles["dynamax"]) return undefined;
      if (state.config.oncePerPokemon && this.multiDynaUsed) return undefined;
    }
    return originalGetDynamaxRequest.apply(this, arguments);
  };

  const originalRunAction = Battle.prototype.runAction;
  Battle.prototype.runAction = function (action) {
    const starting = action.choice === "runDynamax" && action.pokemon && applies(action.pokemon.side) &&
      !action.pokemon.volatiles["dynamax"];
    const result = originalRunAction.apply(this, arguments);
    if (starting && action.pokemon.volatiles["dynamax"]) {
      action.pokemon.multiDynaUsed = true;
      action.pokemon.side.multiDynaUsed = used(action.pokemon.side) + 1;
    }
    return result;
  };

  // A Max Move and the move it is based on can have different targets, so the target picked for
  // the Max Move has to be adapted when only the normal move is used.
  function targetForNormalMove(side, moveText, targetLoc) {
    const pokemon = side.active[side.getChoiceIndex()];
    const request = side.activeRequest && side.activeRequest.active && side.activeRequest.active[side.getChoiceIndex()];
    if (!pokemon || !request) return targetLoc;
    const index = Number(moveText) - 1;
    const id = String(moveText).toLowerCase().replace(/[^a-z0-9]+/g, "");
    const move = request.moves[index] || request.moves.find((m) => m.id === id);
    if (!move) return targetLoc;

    const target = move.target || "normal";
    if (!side.battle.actions.targetTypeChoices(target)) return 0;
    if (targetLoc && side.battle.validTargetLoc(targetLoc, pokemon, target)) return targetLoc;
    const count = side.active.length;
    if (count < 2) return targetLoc;
    const candidates = [];
    for (let i = 1; i <= count; i++) candidates.push(i);
    for (let i = 1; i <= count; i++) candidates.push(-i);
    const valid = candidates.filter((loc) => side.battle.validTargetLoc(loc, pokemon, target));
    const alive = valid.find((loc) => {
      const mon = pokemon.getAtLoc(loc);
      return mon && !mon.fainted;
    });
    return alive || valid[0] || targetLoc;
  }

  const originalChooseMove = Side.prototype.chooseMove;
  Side.prototype.chooseMove = function (moveText, targetLoc, event) {
    if (event !== "dynamax" || !applies(this)) {
      return originalChooseMove.apply(this, arguments);
    }

    const pending = this.choice.actions.filter((a) => a.dynamax).length;
    if (pending > 0 && (!state.config.sameTurn || used(this) + pending >= limit())) {
      // Keep the move, drop the Dynamax instead of rejecting the whole turn.
      return originalChooseMove.call(this, moveText, targetForNormalMove(this, moveText, targetLoc), "");
    }

    const previous = this.choice.dynamax;
    this.choice.dynamax = false;
    try {
      return originalChooseMove.call(this, moveText, targetLoc, event);
    } finally {
      this.choice.dynamax = previous || this.choice.dynamax;
    }
  };

  state.patched = true;
  return "patched";
})();
