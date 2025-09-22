function simulateTopUp(event) {
    event.preventDefault();  

    const topUpAmountEl = document.getElementById("topUpAmount");
    let topUpAmount = parseInt(topUpAmountEl.value.trim());  // Mengonversi input menjadi angka

    if (isNaN(topUpAmount) || topUpAmount < 10000 || topUpAmount > 100000) {
        alert("Nominal top-up harus berupa angka antara Rp 10.000 dan Rp 100.000.");
        return;
    }

    const currentBalanceEl = document.getElementById("currentBalance");
    let currentBalance = parseInt(currentBalanceEl.textContent.replace(/[^0-9]/g, ''));  
    currentBalance += topUpAmount;

    currentBalanceEl.textContent = currentBalance.toLocaleString();
    topUpAmountEl.value = ""; 

    alert(`Top-up berhasil! Saldo baru Anda: Rp ${currentBalance.toLocaleString()}`);

    const topUpModal = new bootstrap.Modal(document.getElementById('topUpModal'));
    topUpModal.hide();

    const topUpForm = document.getElementById("topUpForm");
    topUpForm.querySelector('[name="saldo"]').value = topUpAmount;  
    topUpForm.submit();  
}

document.getElementById("topUpForm").addEventListener("submit", function (event) {
    const submitBtn = document.getElementById("submitTopUp");
    submitBtn.disabled = true;  
});

document.getElementById("reservasi-btn").addEventListener("click", function () {
    document.getElementById("reservasi-section").style.display = "block";
    document.getElementById("pengaturan-section").style.display = "none";
    this.classList.add("active");
    document.getElementById("pengaturan-btn").classList.remove("active");
});

document.getElementById("pengaturan-btn").addEventListener("click", function () {
    document.getElementById("reservasi-section").style.display = "none";
    document.getElementById("pengaturan-section").style.display = "block";
    this.classList.add("active");
    document.getElementById("reservasi-btn").classList.remove("active");
});

// Default: Show Reservasi Section on load
document.getElementById("reservasi-section").style.display = "block";
document.getElementById("pengaturan-section").style.display = "none";
document.getElementById("reservasi-btn").classList.add("active");
