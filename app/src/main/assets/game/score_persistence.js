// Keep the best score independent of the local HTTP server's port.
// The existing localStorage value is migrated on first launch of this version.
(function () {
    var originalGet = window.getItem;
    var originalSave = window.saveItem;
    var key = 'box_best_score';

    function validScore(value) {
        if (value === null || value === undefined || !/^\d+$/.test(String(value))) return null;
        var number = Number(value);
        return isFinite(number) && number >= 0 && number <= 2147483647 ? Math.floor(number) : null;
    }

    function nativeCall(command) {
        try {
            if (typeof jacob !== 'undefined' && jacob && typeof jacob.do_event === 'function') {
                return jacob.do_event(command);
            }
        } catch (error) { /* Browser mode still uses localStorage. */ }
        return null;
    }

    window.getItem = function (name) {
        var local = originalGet(name);
        if (String(name) !== key) return local;
        var localScore = validScore(local);
        var nativeScore = validScore(nativeCall('get_best_score'));
        if (nativeScore === null) return local;
        var best = Math.max(localScore === null ? 0 : localScore, nativeScore);
        if (best > nativeScore) nativeCall('save_best_score|' + best);
        if (localScore === null || best > localScore) originalSave(key, best);
        return String(best);
    };

    window.saveItem = function (name, value) {
        if (String(name) !== key) return originalSave(name, value);
        var score = validScore(value);
        if (score === null) return;
        var previous = validScore(window.getItem(key));
        var best = Math.max(score, previous === null ? 0 : previous);
        originalSave(key, best);
        nativeCall('save_best_score|' + best);
    };
})();
