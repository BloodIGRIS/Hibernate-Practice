/* ==========================================================================
   OneVistaCare (OVC) - lightweight canvas charts (no external libraries)
   Reads configuration from data attributes on <canvas>:

     data-chart   "bar" | "line" | "doughnut"
     data-labels  pipe separated labels, e.g. "Jul|Aug|Sep"
     data-values  pipe separated numbers, e.g. "4|7|2"
     data-color   single colour for bar / line charts
     data-colors  pipe separated colours for doughnut slices
     data-format  "number" (default) or "currency" (adds the rupee symbol)
   ========================================================================== */
(function (window, document) {
    'use strict';

    var FONT = '"Red Hat Text", "Segoe UI", Arial, sans-serif';
    var PALETTE = ['#1b6650', '#1d5b79', '#a8631a', '#0d6b46', '#b3261e', '#6d4c8f', '#4a6572'];
    var AXIS_COLOR = '#566a63';
    var GRID_COLOR = '#e3eae4';
    var LABEL_COLOR = '#2e423b';
    var EMPTY_COLOR = '#566a63';
    var RUPEE = '\u20B9';

    /* ----------------------------- helpers ----------------------------- */

    function parseList(raw) {
        if (raw === null || raw === undefined) {
            return [];
        }
        var text = String(raw).trim();
        if (text === '') {
            return [];
        }
        return text.split('|').map(function (part) {
            return part.trim();
        });
    }

    function parseValues(raw) {
        return parseList(raw).map(function (part) {
            var number = parseFloat(part);
            return isNaN(number) ? 0 : number;
        });
    }

    function formatValue(value, format) {
        var number = Number(value) || 0;
        var text = number.toLocaleString('en-US', { maximumFractionDigits: 2 });
        return format === 'currency' ? RUPEE + text : text;
    }

    function trimZero(number) {
        return String(Math.round(number * 10) / 10);
    }

    function formatTick(value) {
        var n = Number(value) || 0;
        if (Math.abs(n) >= 1000000) {
            return trimZero(n / 1000000) + 'M';
        }
        if (Math.abs(n) >= 1000) {
            return trimZero(n / 1000) + 'k';
        }
        return Math.round(n * 100) / 100 === Math.round(n) ? String(Math.round(n)) : trimZero(n);
    }

    // Picks an axis maximum that splits into four tidy steps (1, 1.5, 2, 2.5,
    // 3, 4, 5, 8 or 10). Whole-count charts always land on integer steps.
    function niceMax(maxValue, wholeCounts) {
        if (!isFinite(maxValue) || maxValue <= 0) {
            return 4;
        }
        if (wholeCounts) {
            var rawWholeStep = Math.max(1, Math.ceil(maxValue) / 4);
            var wholeExponent = Math.floor(Math.log10(rawWholeStep));
            var wholeMagnitude = Math.pow(10, wholeExponent);
            var wholeFraction = rawWholeStep / wholeMagnitude;
            var wholeNice;
            if (wholeFraction <= 1) {
                wholeNice = 1;
            } else if (wholeFraction <= 1.5) {
                wholeNice = 1.5;
            } else if (wholeFraction <= 2) {
                wholeNice = 2;
            } else if (wholeFraction <= 2.5) {
                wholeNice = 2.5;
            } else if (wholeFraction <= 3) {
                wholeNice = 3;
            } else if (wholeFraction <= 4) {
                wholeNice = 4;
            } else if (wholeFraction <= 5) {
                wholeNice = 5;
            } else if (wholeFraction <= 8) {
                wholeNice = 8;
            } else {
                wholeNice = 10;
            }
            var wholeStep = wholeNice * wholeMagnitude;
            if (Math.abs(wholeStep - Math.round(wholeStep)) > 1e-9) {
                wholeStep = Math.ceil(wholeStep);
            }
            return Math.max(wholeStep * 4, 4);
        }
        var rawStep = maxValue / 4;
        var exponent = Math.floor(Math.log10(rawStep));
        var fraction = rawStep / Math.pow(10, exponent);
        var niceFraction;
        if (fraction <= 1) {
            niceFraction = 1;
        } else if (fraction <= 2) {
            niceFraction = 2;
        } else if (fraction <= 2.5) {
            niceFraction = 2.5;
        } else if (fraction <= 5) {
            niceFraction = 5;
        } else {
            niceFraction = 10;
        }
        return niceFraction * Math.pow(10, exponent) * 4;
    }

    function hexToRgba(hex, alpha) {
        var value = String(hex || '').replace('#', '');
        if (value.length === 3) {
            value = value[0] + value[0] + value[1] + value[1] + value[2] + value[2];
        }
        var number = parseInt(value, 16);
        if (isNaN(number) || value.length !== 6) {
            return hex;
        }
        return 'rgba(' + ((number >> 16) & 255) + ',' + ((number >> 8) & 255) + ',' + (number & 255) + ',' + alpha + ')';
    }

    function truncate(ctx, text, maxWidth) {
        var value = String(text === null || text === undefined ? '' : text);
        if (ctx.measureText(value).width <= maxWidth) {
            return value;
        }
        var cut = value;
        while (cut.length > 1 && ctx.measureText(cut + '\u2026').width > maxWidth) {
            cut = cut.slice(0, -1);
        }
        return cut + '\u2026';
    }

    function setupCanvas(canvas) {
        var rect = canvas.getBoundingClientRect();
        if (rect.width < 1 || rect.height < 1) {
            return null;
        }
        var width = Math.max(Math.round(rect.width), 200);
        var height = Math.max(Math.round(rect.height), 140);
        var dpr = window.devicePixelRatio || 1;
        canvas.width = Math.round(width * dpr);
        canvas.height = Math.round(height * dpr);
        var ctx = canvas.getContext('2d');
        ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
        ctx.clearRect(0, 0, width, height);
        return { ctx: ctx, width: width, height: height };
    }

    function drawEmpty(ctx, width, height) {
        ctx.fillStyle = EMPTY_COLOR;
        ctx.font = '13px ' + FONT;
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText('No data available for this chart yet.', width / 2, height / 2);
    }

    // Bar with rounded top corners and square base.
    function roundedBar(ctx, x, y, w, h, r) {
        if (w <= 0 || h <= 0) {
            return;
        }
        var radius = Math.min(r, w / 2, h);
        ctx.beginPath();
        ctx.moveTo(x + radius, y);
        ctx.lineTo(x + w - radius, y);
        ctx.quadraticCurveTo(x + w, y, x + w, y + radius);
        ctx.lineTo(x + w, y + h);
        ctx.lineTo(x, y + h);
        ctx.lineTo(x, y + radius);
        ctx.quadraticCurveTo(x, y, x + radius, y);
        ctx.closePath();
    }

    function roundedRect(ctx, x, y, w, h, r) {
        var radius = Math.min(r, w / 2, h / 2);
        ctx.beginPath();
        ctx.moveTo(x + radius, y);
        ctx.lineTo(x + w - radius, y);
        ctx.quadraticCurveTo(x + w, y, x + w, y + radius);
        ctx.lineTo(x + w, y + h - radius);
        ctx.quadraticCurveTo(x + w, y + h, x + w - radius, y + h);
        ctx.lineTo(x + radius, y + h);
        ctx.quadraticCurveTo(x, y + h, x, y + h - radius);
        ctx.lineTo(x, y + radius);
        ctx.quadraticCurveTo(x, y, x + radius, y);
        ctx.closePath();
    }

    /* ----------------------------- bar chart ----------------------------- */

    function drawBar(ctx, width, height, labels, values, color, format) {
        if (!labels.length || !values.length) {
            drawEmpty(ctx, width, height);
            return;
        }
        var maxValue = Math.max.apply(null, values);
        if (maxValue <= 0) {
            drawEmpty(ctx, width, height);
            return;
        }

        var left = format === 'currency' ? 56 : 46;
        var right = 10;
        var top = 24;
        var bottom = 28;
        var angle = Math.PI / 5;
        var cosA = Math.cos(angle);
        var sinA = Math.sin(angle);

        ctx.font = '11px ' + FONT;
        var widestLabel = 0;
        labels.forEach(function (label) {
            widestLabel = Math.max(widestLabel, ctx.measureText(label).width);
        });
        var plotWidth = width - left - right;
        var slot = plotWidth / labels.length;
        var rotate = labels.length > 1 && widestLabel > slot - 8;
        var labelWidth = Math.min(widestLabel, 132);
        if (rotate) {
            // Long names are turned diagonally and centred under each bar.
            // The whole label sits below the baseline, so the bottom margin
            // covers its full height, and the plot reserves room on the right
            // for the half of the last label that leans past its bar.
            bottom = Math.max(bottom, Math.min(100, Math.ceil(labelWidth * sinA) + 18));
            for (var pass = 0; pass < 2; pass++) {
                slot = (width - left - right) / labels.length;
                var sideRoom = Math.ceil((labelWidth * cosA) / 2 - slot / 2 + 6);
                if (sideRoom > right) {
                    right = sideRoom;
                }
            }
            plotWidth = width - left - right;
            slot = plotWidth / labels.length;
        }
        var plotHeight = height - top - bottom;
        if (plotHeight < 40) {
            drawEmpty(ctx, width, height);
            return;
        }
        var baseline = top + plotHeight;
        var max = niceMax(maxValue, format !== 'currency');
        var steps = 4;

        // Grid lines and y-axis ticks
        ctx.font = '11px ' + FONT;
        ctx.textAlign = 'right';
        ctx.textBaseline = 'middle';
        for (var i = 0; i <= steps; i++) {
            var tickValue = max * i / steps;
            var y = baseline - (plotHeight * i / steps);
            ctx.strokeStyle = i === 0 ? '#c5d2c8' : GRID_COLOR;
            ctx.lineWidth = 1;
            ctx.beginPath();
            ctx.moveTo(left, Math.round(y) + 0.5);
            ctx.lineTo(left + plotWidth, Math.round(y) + 0.5);
            ctx.stroke();
            ctx.fillStyle = AXIS_COLOR;
            ctx.fillText((format === 'currency' ? RUPEE : '') + formatTick(tickValue), left - 8, y);
        }

        var barWidth = Math.max(8, Math.min(38, slot * 0.56));
        labels.forEach(function (label, index) {
            var value = values[index] || 0;
            var barHeight = (value / max) * plotHeight;
            var x = left + slot * index + (slot - barWidth) / 2;
            var y = baseline - barHeight;

            if (barHeight > 0.5) {
                var gradient = ctx.createLinearGradient(0, y, 0, baseline);
                gradient.addColorStop(0, color);
                gradient.addColorStop(1, hexToRgba(color, 0.72));
                ctx.fillStyle = gradient;
                roundedBar(ctx, x, y, barWidth, Math.max(barHeight, 2), 4);
                ctx.fill();

                if (labels.length <= 10) {
                    ctx.fillStyle = LABEL_COLOR;
                    ctx.font = '600 11px ' + FONT;
                    ctx.textAlign = 'center';
                    ctx.textBaseline = 'bottom';
                    ctx.fillText(formatValue(value, format), x + barWidth / 2, Math.max(y - 5, 11));
                }
            }

            ctx.fillStyle = AXIS_COLOR;
            ctx.font = '11px ' + FONT;
            ctx.textBaseline = 'middle';
            if (rotate) {
                var anchorX = x + barWidth / 2;
                var room = Math.min(anchorX - 4, width - anchorX - 4);
                var allowed = Math.min(132, (2 * room) / cosA);
                var shown = truncate(ctx, label, allowed);
                var reach = Math.min(ctx.measureText(shown).width, allowed) * sinA;
                ctx.save();
                ctx.translate(anchorX, baseline + 10 + reach / 2);
                ctx.rotate(-angle);
                ctx.textAlign = 'center';
                ctx.textBaseline = 'middle';
                ctx.fillText(shown, 0, 0);
                ctx.restore();
            } else {
                ctx.textAlign = 'center';
                ctx.fillText(truncate(ctx, label, Math.max(slot - 4, 24)), x + barWidth / 2, baseline + 16);
            }
        });
    }

    /* ----------------------------- line chart ----------------------------- */

    function drawLine(ctx, width, height, labels, values, color, format) {
        if (!labels.length || !values.length) {
            drawEmpty(ctx, width, height);
            return;
        }
        var maxValue = Math.max.apply(null, values);
        if (maxValue <= 0) {
            drawEmpty(ctx, width, height);
            return;
        }

        var left = format === 'currency' ? 56 : 46;
        var right = 18;
        var top = 26;
        var bottom = 30;
        var plotWidth = width - left - right;
        var plotHeight = height - top - bottom;
        if (plotWidth < 40 || plotHeight < 40) {
            drawEmpty(ctx, width, height);
            return;
        }
        var baseline = top + plotHeight;
        var max = niceMax(maxValue, format !== 'currency');
        var steps = 4;

        ctx.font = '11px ' + FONT;
        for (var i = 0; i <= steps; i++) {
            var tickValue = max * i / steps;
            var gridY = baseline - (plotHeight * i / steps);
            ctx.strokeStyle = i === 0 ? '#c5d2c8' : GRID_COLOR;
            ctx.lineWidth = 1;
            ctx.beginPath();
            ctx.moveTo(left, Math.round(gridY) + 0.5);
            ctx.lineTo(left + plotWidth, Math.round(gridY) + 0.5);
            ctx.stroke();
            ctx.fillStyle = AXIS_COLOR;
            ctx.textAlign = 'right';
            ctx.textBaseline = 'middle';
            ctx.fillText((format === 'currency' ? RUPEE : '') + formatTick(tickValue), left - 8, gridY);
        }

        var count = values.length;
        function pointX(index) {
            return count === 1 ? left + plotWidth / 2 : left + (plotWidth * index / (count - 1));
        }
        function pointY(value) {
            return baseline - ((value || 0) / max) * plotHeight;
        }

        // Soft area under the line
        var area = ctx.createLinearGradient(0, top, 0, baseline);
        area.addColorStop(0, hexToRgba(color, 0.22));
        area.addColorStop(1, hexToRgba(color, 0.01));
        ctx.beginPath();
        values.forEach(function (value, index) {
            var px = pointX(index);
            var py = pointY(value);
            if (index === 0) {
                ctx.moveTo(px, py);
            } else {
                ctx.lineTo(px, py);
            }
        });
        ctx.lineTo(pointX(count - 1), baseline);
        ctx.lineTo(pointX(0), baseline);
        ctx.closePath();
        ctx.fillStyle = area;
        ctx.fill();

        // Line
        ctx.beginPath();
        values.forEach(function (value, index) {
            var px = pointX(index);
            var py = pointY(value);
            if (index === 0) {
                ctx.moveTo(px, py);
            } else {
                ctx.lineTo(px, py);
            }
        });
        ctx.strokeStyle = color;
        ctx.lineWidth = 2.2;
        ctx.lineJoin = 'round';
        ctx.lineCap = 'round';
        ctx.stroke();

        // Points, value labels and x labels
        values.forEach(function (value, index) {
            var px = pointX(index);
            var py = pointY(value);

            ctx.beginPath();
            ctx.arc(px, py, 4, 0, Math.PI * 2);
            ctx.fillStyle = '#ffffff';
            ctx.fill();
            ctx.lineWidth = 2;
            ctx.strokeStyle = color;
            ctx.stroke();

            if (count <= 7 && (value || 0) > 0) {
                ctx.font = '600 11px ' + FONT;
                ctx.textBaseline = 'bottom';
                var text = formatValue(value, format);
                var textWidth = ctx.measureText(text).width;
                var labelX = px;
                var align = 'center';
                if (px - textWidth / 2 < 4) {
                    align = 'left';
                    labelX = 4;
                } else if (px + textWidth / 2 > width - 4) {
                    align = 'right';
                    labelX = width - 4;
                }
                ctx.fillStyle = LABEL_COLOR;
                ctx.textAlign = align;
                ctx.fillText(text, labelX, Math.max(py - 9, 13));
            }

            ctx.fillStyle = AXIS_COLOR;
            ctx.font = '11px ' + FONT;
            ctx.textAlign = 'center';
            ctx.textBaseline = 'middle';
            ctx.fillText(truncate(ctx, labels[index] || '', Math.max(plotWidth / count - 4, 26)), px, baseline + 16);
        });
    }

    /* ---------------------------- doughnut chart ---------------------------- */

    function drawDoughnut(ctx, width, height, labels, values, colors, format) {
        var segments = [];
        var total = 0;
        labels.forEach(function (label, index) {
            var value = values[index] || 0;
            if (value > 0) {
                segments.push({ label: label, value: value, color: colors[index % colors.length] });
                total += value;
            }
        });
        if (!segments.length || total <= 0) {
            drawEmpty(ctx, width, height);
            return;
        }

        var wide = width >= 430;
        var diameter;
        var cx;
        var cy;
        if (wide) {
            diameter = Math.max(84, Math.min(height - 36, 188));
            cx = 22 + diameter / 2;
            cy = height / 2;
        } else {
            diameter = Math.max(84, Math.min(width - 48, height - 96));
            cx = width / 2;
            cy = 14 + diameter / 2;
        }
        var radius = diameter / 2;
        var inner = radius * 0.62;

        var start = -Math.PI / 2;
        segments.forEach(function (segment) {
            var angle = (segment.value / total) * Math.PI * 2;
            ctx.beginPath();
            ctx.moveTo(cx, cy);
            ctx.arc(cx, cy, radius, start, start + angle);
            ctx.closePath();
            ctx.fillStyle = segment.color;
            ctx.fill();
            ctx.lineWidth = 2;
            ctx.strokeStyle = '#ffffff';
            ctx.stroke();
            start += angle;
        });

        // Cut out the centre
        ctx.beginPath();
        ctx.arc(cx, cy, inner, 0, Math.PI * 2);
        ctx.fillStyle = '#ffffff';
        ctx.fill();

        // Centre figure
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillStyle = '#11211d';
        ctx.font = '700 ' + (wide ? 22 : 20) + 'px ' + FONT;
        ctx.fillText(formatValue(total, format), cx, cy - 7);
        ctx.fillStyle = '#566a63';
        ctx.font = '600 11px ' + FONT;
        ctx.fillText('Total', cx, cy + 13);

        // Legend
        var lineHeight = 20;
        if (wide) {
            var legendX = cx + radius + 26;
            var legendY = cy - (segments.length * lineHeight) / 2 + lineHeight / 2;
            segments.forEach(function (segment) {
                ctx.fillStyle = segment.color;
                roundedRect(ctx, legendX, legendY - 5, 10, 10, 3);
                ctx.fill();

                ctx.font = '12px ' + FONT;
                ctx.fillStyle = '#2e423b';
                ctx.textAlign = 'left';
                ctx.textBaseline = 'middle';
                ctx.fillText(truncate(ctx, segment.label, Math.max(width - legendX - 88, 36)), legendX + 16, legendY);

                ctx.font = '600 12px ' + FONT;
                ctx.fillStyle = '#11211d';
                ctx.textAlign = 'right';
                ctx.fillText(formatValue(segment.value, format), width - 14, legendY);
                legendY += lineHeight;
            });
        } else {
            // Compact legend: wrap items into rows underneath the ring
            var maxWidth = width - 20;
            var rows = [];
            var current = { items: [], width: 0 };
            ctx.font = '12px ' + FONT;
            segments.forEach(function (segment) {
                var text = segment.label + ' ' + formatValue(segment.value, format);
                var itemWidth = 10 + 6 + ctx.measureText(text).width + 16;
                if (current.items.length && current.width + itemWidth > maxWidth) {
                    rows.push(current);
                    current = { items: [], width: 0 };
                }
                current.items.push({ segment: segment, text: text, width: itemWidth });
                current.width += itemWidth;
            });
            if (current.items.length) {
                rows.push(current);
            }
            var startY = cy + radius + 20;
            rows.forEach(function (row, rowIndex) {
                var totalWidth = row.width - 16;
                var x0 = Math.max(10, (width - totalWidth) / 2);
                row.items.forEach(function (item) {
                    ctx.fillStyle = item.segment.color;
                    roundedRect(ctx, x0, startY + rowIndex * lineHeight - 5, 10, 10, 3);
                    ctx.fill();
                    ctx.fillStyle = '#2e423b';
                    ctx.font = '12px ' + FONT;
                    ctx.textAlign = 'left';
                    ctx.textBaseline = 'middle';
                    ctx.fillText(item.text, x0 + 16, startY + rowIndex * lineHeight);
                    x0 += item.width;
                });
            });
        }
    }

    /* ------------------------------- public ------------------------------- */

    function render(canvas) {
        if (!canvas || !canvas.getContext) {
            return;
        }
        var type = canvas.getAttribute('data-chart');
        var labels = parseList(canvas.getAttribute('data-labels'));
        var values = parseValues(canvas.getAttribute('data-values'));
        var format = canvas.getAttribute('data-format') || 'number';
        var color = canvas.getAttribute('data-color') || PALETTE[0];
        var colors = parseList(canvas.getAttribute('data-colors'));
        if (!colors.length) {
            colors = PALETTE;
        }

        var size = setupCanvas(canvas);
        if (!size) {
            return;
        }
        var ctx = size.ctx;
        if (type === 'bar') {
            drawBar(ctx, size.width, size.height, labels, values, color, format);
        } else if (type === 'line') {
            drawLine(ctx, size.width, size.height, labels, values, color, format);
        } else if (type === 'doughnut') {
            drawDoughnut(ctx, size.width, size.height, labels, values, colors, format);
        }
    }

    function renderAll(root) {
        var scope = root || document;
        var canvases = scope.querySelectorAll('canvas[data-chart]');
        Array.prototype.forEach.call(canvases, render);
    }

    window.HospitalCharts = {
        render: render,
        renderAll: renderAll,
        palette: PALETTE
    };
})(window, document);
