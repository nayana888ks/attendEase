document.addEventListener('DOMContentLoaded', function () {
    const rows = document.querySelectorAll('#studentTable tbody tr');
    const searchInput = document.getElementById('studentSearch');
    const presentCountEl = document.getElementById('presentCount');
    const absentCountEl = document.getElementById('absentCount');
    const submitBtn = document.getElementById('submitBtn');
    const submitMsg = document.getElementById('submitMsg');

    function updateCounts() {
        let present = 0, absent = 0;
        rows.forEach(row => {
            const checked = row.querySelector('input[type="radio"]:checked');
            if (checked) {
                if (checked.value === 'PRESENT') present++;
                else absent++;
            }
        });
        presentCountEl.textContent = present;
        absentCountEl.textContent = absent;
    }

    rows.forEach(row => {
        row.querySelectorAll('input[type="radio"]').forEach(radio => {
            radio.addEventListener('change', updateCounts);
        });
    });

    if (searchInput) {
        searchInput.addEventListener('input', function () {
            const query = this.value.toLowerCase();
            rows.forEach(row => {
                const name = row.getAttribute('data-name').toLowerCase();
                const usn = row.getAttribute('data-usn').toLowerCase();
                row.style.display = (name.includes(query) || usn.includes(query)) ? '' : 'none';
            });
        });
    }

    if (submitBtn) {
        submitBtn.addEventListener('click', function () {
            const assignmentId = document.getElementById('assignmentId').value;
            const attendanceDate = document.getElementById('attendanceDate').value;

            const students = [];
            rows.forEach(row => {
                const studentId = row.querySelector('.student-id').value;
                const name = row.querySelector('.student-name').value;
                const usn = row.querySelector('.student-usn').value;
                const checked = row.querySelector('input[type="radio"]:checked');
                const status = checked ? checked.value : 'ABSENT';
                students.push({ studentId: parseInt(studentId), name, usn, status });
            });

            const payload = {
                teachingAssignmentId: parseInt(assignmentId),
                attendanceDate: attendanceDate,
                students: students
            };

            fetch('/lecturer/submit-attendance', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            }).then(response => {
                if (response.redirected) {
                    window.location.href = response.url;
                } else if (response.ok) {
                    submitMsg.style.color = '#1e8f5e';
                    submitMsg.textContent = 'Attendance submitted successfully.';
                } else {
                    return response.text().then(text => { throw new Error(text); });
                }
            }).catch(err => {
                submitMsg.style.color = '#c0392b';
                submitMsg.textContent = 'Error: ' + err.message;
            });
        });
    }

    updateCounts();
});