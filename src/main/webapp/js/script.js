(function () {
    "use strict";

    const timer = document.getElementById("examTimer");
    const form = document.getElementById("examForm");
    if (!timer || !form) return;

    const deadlineText = timer.dataset.deadline;
    const deadline = new Date(deadlineText);
    const submitButton = document.getElementById("submitExam");
    let submittedAutomatically = false;

    if (Number.isNaN(deadline.getTime())) {
        timer.textContent = "Timer unavailable";
        return;
    }

    function updateTimer() {
        const remaining = Math.max(0, deadline.getTime() - Date.now());
        const totalSeconds = Math.floor(remaining / 1000);
        const minutes = Math.floor(totalSeconds / 60);
        const seconds = totalSeconds % 60;
        timer.textContent = String(minutes).padStart(2, "0") + ":" + String(seconds).padStart(2, "0");

        if (remaining === 0 && !submittedAutomatically) {
            submittedAutomatically = true;
            timer.textContent = "00:00";
            form.requestSubmit();
        }
    }

    form.addEventListener("submit", function (event) {
        if (!submittedAutomatically && !window.confirm("Submit your examination now? You cannot change answers after submission.")) {
            event.preventDefault();
            return;
        }
        submittedAutomatically = true;
        if (submitButton) {
            submitButton.disabled = true;
            submitButton.textContent = "Submitting...";
        }
    });

    updateTimer();
    window.setInterval(updateTimer, 1000);
}());
