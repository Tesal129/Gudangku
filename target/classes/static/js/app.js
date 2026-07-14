// GudangKu - Main JavaScript

function toggleSidebar() {
    const sidebar = document.getElementById('sidebar');
    const mainContent = document.getElementById('mainContent');
    if (!sidebar || !mainContent) return;

    sidebar.classList.toggle('open');

    if (window.innerWidth > 768) {
        mainContent.style.marginLeft = sidebar.classList.contains('open') ? '250px' : '0';
    }
}

// Auto-dismiss alerts after 4 seconds
document.addEventListener('DOMContentLoaded', function () {
    const alerts = document.querySelectorAll('.alert.alert-dismissible');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            const bsAlert = new bootstrap.Alert(alert);
            bsAlert.close();
        }, 4000);
    });
});

// Confirm delete
function confirmHapus(form) {
    if (confirm('Apakah Anda yakin ingin menghapus data ini?')) {
        form.submit();
    }
}

// Disable submit button and show loading text on form submit
document.addEventListener('submit', function (e) {
    const form = e.target;
    if (!(form instanceof HTMLFormElement)) return;

    const btn = form.querySelector('button[type="submit"]');
    if (!btn) return;

    btn.dataset.originalText = btn.innerHTML;
    btn.innerHTML = 'Memproses...';
    btn.disabled = true;

document.addEventListener("DOMContentLoaded", () => {

    console.log("GudangKu Loaded");

});
});

