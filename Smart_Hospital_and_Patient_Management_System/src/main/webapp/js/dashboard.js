/* ==========================================================================
   OneVistaCare (OVC) - draws every <canvas data-chart> on the page and redraws
   them when the window is resized or web fonts finish loading.
   ========================================================================== */
(function (window, document) {
    'use strict';

    function drawCharts() {
        if (!window.HospitalCharts) {
            return;
        }
        window.HospitalCharts.renderAll(document);
    }

    function init() {
        // First paint happens after layout so the canvases have real sizes.
        window.requestAnimationFrame(drawCharts);

        var resizeTimer = null;
        window.addEventListener('resize', function () {
            window.clearTimeout(resizeTimer);
            resizeTimer = window.setTimeout(drawCharts, 160);
        });

        if (document.fonts && document.fonts.ready && typeof document.fonts.ready.then === 'function') {
            document.fonts.ready.then(drawCharts);
        }
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})(window, document);
