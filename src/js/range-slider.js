/* ==========================================================================
   range-slider.js - Thanh trượt hai đầu (khoảng "từ ... đến ...") dùng chung.
   - Đầu trái (low) không bao giờ vượt quá đầu phải (high) và ngược lại; có thể đặt khoảng cách tối thiểu (gap).
   - Kéo bằng chuột / cảm ứng, hoặc dùng bàn phím: mũi tên (1 bước), PageUp/PageDown (4 bước), Home/End.
   - Hai đầu trùng nhau thì hướng kéo đầu tiên quyết định kéo đầu nào (kéo sang trái = đầu trái).

   Cách dùng:
     const slider = DualRangeSlider.create(document.getElementById("hop"), {
         min: 0, max: 1440, step: 15, gap: 15,
         format: function (value, isHigh) { return "..." },   // chữ hiển thị cho từng giá trị
         ariaLabelLow: "Giờ bắt đầu", ariaLabelHigh: "Giờ kết thúc",
         onChange: function (low, high) { ... }
     });
     slider.getValues()  -> { low, high }
     slider.setValues(low, high)
     slider.reset()      -> về toàn khoảng (min, max)
     slider.isDefault()  -> true nếu đang ở toàn khoảng (nghĩa là "không lọc")

   Tùy chọn gọn cho khung hẹp (bộ lọc):
     compact: true        -> thanh mảnh, ít chiếm chỗ
     readoutEl: phần tử   -> ghi "từ - đến" vào phần tử này (VD ngay trên dòng nhãn) thay vì hai ô giá trị phía trên thanh
   ========================================================================== */
(function (global) {
    "use strict";

    function create(root, options) {
        const opts = Object.assign({
            min: 0, max: 100, step: 1, gap: 0,
            format: function (value) { return String(value); },
            ariaLabelLow: "Giá trị nhỏ nhất",
            ariaLabelHigh: "Giá trị lớn nhất",
            compact: false,
            readoutEl: null,
            onChange: function () {}
        }, options || {});

        let low = opts.min;
        let high = opts.max;

        root.classList.add("drs");
        if (opts.compact) {
            root.classList.add("drs-compact");
        }
        root.innerHTML =
            (opts.readoutEl ? '' :
            '<div class="drs-readout" aria-live="polite">' +
                '<span class="drs-val drs-val-low"></span>' +
                '<span class="drs-sep">đến</span>' +
                '<span class="drs-val drs-val-high"></span>' +
            '</div>') +
            '<div class="drs-track">' +
                '<div class="drs-rail"></div>' +
                '<div class="drs-fill"></div>' +
                '<button type="button" class="drs-thumb drs-thumb-low" role="slider"></button>' +
                '<button type="button" class="drs-thumb drs-thumb-high" role="slider"></button>' +
            '</div>';

        const track = root.querySelector(".drs-track");
        const fill = root.querySelector(".drs-fill");
        const lowThumb = root.querySelector(".drs-thumb-low");
        const highThumb = root.querySelector(".drs-thumb-high");
        const lowText = root.querySelector(".drs-val-low");
        const highText = root.querySelector(".drs-val-high");

        lowThumb.setAttribute("aria-label", opts.ariaLabelLow);
        highThumb.setAttribute("aria-label", opts.ariaLabelHigh);

        function snap(value) {
            const steps = Math.round((value - opts.min) / opts.step);
            return Math.min(opts.max, Math.max(opts.min, opts.min + steps * opts.step));
        }

        function percent(value) {
            return ((value - opts.min) / (opts.max - opts.min)) * 100;
        }

        function render() {
            lowThumb.style.left = percent(low) + "%";
            highThumb.style.left = percent(high) + "%";
            fill.style.left = percent(low) + "%";
            fill.style.width = (percent(high) - percent(low)) + "%";
            if (lowText && highText) {
                lowText.textContent = opts.format(low, false);
                highText.textContent = opts.format(high, true);
            }
            if (opts.readoutEl) {
                opts.readoutEl.textContent = opts.format(low, false) + " – " + opts.format(high, true);
                opts.readoutEl.classList.toggle("drs-active", !(low === opts.min && high === opts.max));
            }

            lowThumb.setAttribute("aria-valuemin", opts.min);
            lowThumb.setAttribute("aria-valuemax", high - opts.gap);
            lowThumb.setAttribute("aria-valuenow", low);
            lowThumb.setAttribute("aria-valuetext", opts.format(low, false));
            highThumb.setAttribute("aria-valuemin", low + opts.gap);
            highThumb.setAttribute("aria-valuemax", opts.max);
            highThumb.setAttribute("aria-valuenow", high);
            highThumb.setAttribute("aria-valuetext", opts.format(high, true));

            // Hai đầu sát nhau: đưa đầu có thể di chuyển ra xa lên trên để luôn nắm được
            lowThumb.style.zIndex = (low >= opts.max - opts.step * 2) ? 3 : 2;
            highThumb.style.zIndex = (low >= opts.max - opts.step * 2) ? 2 : 3;
            root.classList.toggle("drs-active", !(low === opts.min && high === opts.max));
        }

        // Đặt giá trị cho một đầu: luôn giữ low <= high - gap
        function setThumb(which, rawValue) {
            const value = snap(rawValue);
            let changed = false;
            if (which === "low") {
                const next = Math.min(Math.max(value, opts.min), high - opts.gap);
                if (next !== low) { low = next; changed = true; }
            } else {
                const next = Math.max(Math.min(value, opts.max), low + opts.gap);
                if (next !== high) { high = next; changed = true; }
            }
            if (changed) {
                render();
                opts.onChange(low, high);
            }
        }

        function valueFromEvent(event) {
            const rect = track.getBoundingClientRect();
            const ratio = Math.min(1, Math.max(0, (event.clientX - rect.left) / rect.width));
            return opts.min + ratio * (opts.max - opts.min);
        }

        // ---- Kéo thả (chuột + cảm ứng) ----
        let dragging = null;      // "low" | "high" | null
        let pendingTie = false;   // hai đầu trùng nhau, chờ hướng kéo để chọn đầu
        let startX = 0;
        let startValue = 0;       // giá trị tại điểm bấm
        let grabOffset = 0;       // lệch giữa điểm bấm và tâm đầu nắm, để đầu nắm không "nhảy" khi bắt đầu kéo

        track.addEventListener("pointerdown", function (event) {
            if (event.button !== undefined && event.button !== 0) {
                return;
            }
            event.preventDefault();
            track.setPointerCapture(event.pointerId);
            startX = event.clientX;
            const value = valueFromEvent(event);
            startValue = value;
            grabOffset = 0;
            const rect = track.getBoundingClientRect();
            const pixelGap = rect.width * (high - low) / (opts.max - opts.min);
            const onThumb = event.target === lowThumb || event.target === highThumb;

            if (onThumb && pixelGap < 14) {
                // Hai đầu chồng lên nhau: chờ hướng kéo để biết người dùng muốn kéo đầu nào
                dragging = null;
                pendingTie = true;
            } else if (event.target === lowThumb) {
                dragging = "low";
            } else if (event.target === highThumb) {
                dragging = "high";
            } else {
                // Bấm vào thanh: đưa đầu gần hơn tới vị trí bấm
                dragging = Math.abs(value - low) <= Math.abs(value - high) ? "low" : "high";
                setThumb(dragging, value);
            }
            if (dragging) {
                if (onThumb) {
                    grabOffset = value - (dragging === "low" ? low : high);
                }
                (dragging === "low" ? lowThumb : highThumb).focus({ preventScroll: true });
            }
        });

        track.addEventListener("pointermove", function (event) {
            if (!track.hasPointerCapture(event.pointerId)) {
                return;
            }
            if (pendingTie) {
                const dx = event.clientX - startX;
                if (Math.abs(dx) < 3) {
                    return;
                }
                dragging = dx < 0 ? "low" : "high";
                pendingTie = false;
                grabOffset = startValue - (dragging === "low" ? low : high);
                (dragging === "low" ? lowThumb : highThumb).focus({ preventScroll: true });
            }
            if (dragging) {
                setThumb(dragging, valueFromEvent(event) - grabOffset);
            }
        });

        function endDrag(event) {
            dragging = null;
            pendingTie = false;
            if (track.hasPointerCapture(event.pointerId)) {
                track.releasePointerCapture(event.pointerId);
            }
        }
        track.addEventListener("pointerup", endDrag);
        track.addEventListener("pointercancel", endDrag);

        // ---- Bàn phím ----
        function onKey(which) {
            return function (event) {
                const current = which === "low" ? low : high;
                let next = null;
                switch (event.key) {
                    case "ArrowLeft": case "ArrowDown": next = current - opts.step; break;
                    case "ArrowRight": case "ArrowUp": next = current + opts.step; break;
                    case "PageDown": next = current - opts.step * 4; break;
                    case "PageUp": next = current + opts.step * 4; break;
                    case "Home": next = opts.min; break;
                    case "End": next = opts.max; break;
                    default: return;
                }
                event.preventDefault();
                setThumb(which, next);
            };
        }
        lowThumb.addEventListener("keydown", onKey("low"));
        highThumb.addEventListener("keydown", onKey("high"));

        render();

        return {
            getValues: function () { return { low: low, high: high }; },
            setValues: function (newLow, newHigh) {
                low = opts.min;
                high = opts.max;
                setThumb("high", newHigh);
                setThumb("low", newLow);
                render();
            },
            reset: function () {
                low = opts.min;
                high = opts.max;
                render();
            },
            isDefault: function () { return low === opts.min && high === opts.max; }
        };
    }

    global.DualRangeSlider = { create: create };
})(window);
