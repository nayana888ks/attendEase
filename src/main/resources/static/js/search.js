document.addEventListener('DOMContentLoaded', function () {
    const unlockBtn = document.getElementById('unlockBtn');
    const unlockMsg = document.getElementById('unlockMsg');

    if (unlockBtn) {
        unlockBtn.addEventListener('click', function () {
            const sessionId = document.getElementById('sessionIdInput').value;
            if (!sessionId) {
                unlockMsg.style.color = '#c0392b';
                unlockMsg.textContent = 'Please enter a session ID.';
                return;
            }

            fetch('/hod/unlock/' + sessionId, { method: 'POST' })
                .then(response => {
                    if (response.ok) {
                        unlockMsg.style.color = '#1e8f5e';
                        unlockMsg.textContent = 'Attendance session unlocked successfully.';
                    } else {
                        throw new Error('Failed to unlock session.');
                    }
                })
                .catch(err => {
                    unlockMsg.style.color = '#c0392b';
                    unlockMsg.textContent = err.message;
                });
        });
    }
});