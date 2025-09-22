// // buat logout
function confirmLogout(event) {
    // Mencegah navigasi langsung ke /logout
    event.preventDefault();

    // Menampilkan konfirmasi logout
    const userConfirmed = window.confirm("Apakah Anda yakin ingin keluar?");

    if (userConfirmed) {
        // Jika pengguna mengkonfirmasi, redirect ke logout URL
        window.location.href = '/users/logout';
    }
}


// DEFAULT

const scrollUpBtn = document.getElementById('scrollUpBtn');
const navbar = document.querySelector('.navbar');

window.onscroll = function () {
    if (window.scrollY > 50) {
        navbar.classList.add('scrolled');
    } else {
        navbar.classList.remove('scrolled');
    }

    if (document.body.scrollTop > 200 || document.documentElement.scrollTop > 200) {
        scrollUpBtn.classList.add('show');
    } else {
        scrollUpBtn.classList.remove('show');
    }
};

scrollUpBtn.onclick = function () {
    window.scrollTo({ top: 0, behavior: 'smooth' });
};

const navLinks = document.querySelectorAll('.nav-link');
navLinks.forEach(link => {
    link.addEventListener('click', function () {
        navLinks.forEach(nav => nav.classList.remove('active'));
        this.classList.add('active');
    });
});

// buat reservasi
