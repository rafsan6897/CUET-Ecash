document.addEventListener('DOMContentLoaded', function() {
    const openModalBtn = document.getElementById('openPaymentModal');
    const closeModalBtn = document.getElementById('closePaymentModal');
    const cancelModalBtn = document.getElementById('cancelPaymentModal');
    const paymentModal = document.getElementById('paymentModal');
    const proceedToPaymentDetailsBtn = document.getElementById('proceedToPaymentDetails');

    const paymentDetailsModal = document.getElementById('paymentDetailsModal');
    const closePaymentDetailsModalBtn = document.getElementById('closePaymentDetailsModal');
    const cancelPaymentDetailsModalBtn = document.getElementById('cancelPaymentDetailsModal');
    const backToPaymentSetupBtn = document.getElementById('backToPaymentSetup');
    const verifyPaymentBtn = document.getElementById('verifyPaymentBtn'); // New button for payment status

    const paymentStatusModal = document.getElementById('paymentStatusModal'); // Payment Status Modal
    const closePaymentStatusModalBtn = document.getElementById('closePaymentStatusModal');
    const goToDashboardBtn = document.getElementById('goToDashboardBtn');

    const paymentOptionRadios = document.querySelectorAll('input[name="paymentOption"]');
    const paymentMethodButtons = document.querySelectorAll('.payment-method-button'); // Select all payment method buttons

    let selectedMethod = 'BKASH'; // Default selected payment method
    let selectedAmount = 0; // Default amount from "Both" option
    let selectedPaymentType = 'BOTH'; // Default payment type

    // Function to show a modal
    function showModal(modalElement) {
        modalElement.classList.remove('hidden');
        modalElement.classList.add('flex')
    }

    // Function to hide a modal
    function hideModal(modalElement) {
        modalElement.classList.add('hidden');
    }

    // Function to format amount with Bangladeshi Taka symbol
    function formatTaka(amount) {
        return `৳ ${amount.toLocaleString('en-IN')}`; // Using 'en-IN' for Indian numbering system which is common for Taka
    }

    // Event listener for opening the first modal
    if (openModalBtn) {
        openModalBtn.addEventListener('click', function() {
            showModal(paymentModal);
        });
    }

    // Event listeners for closing the first modal
    if (closeModalBtn) {
        closeModalBtn.addEventListener('click', function() {
            hideModal(paymentModal);
        });
    }
    if (cancelModalBtn) {
        cancelModalBtn.addEventListener('click', function() {
            hideModal(paymentModal);
        });
    }
    // Optional: Close first modal when clicking outside of it
    if (paymentModal) {
        paymentModal.addEventListener('click', function(event) {
            if (event.target === paymentModal) {
                hideModal(paymentModal);
            }
        });
    }

    // Event listener for proceeding to payment details
    if (proceedToPaymentDetailsBtn) {
        proceedToPaymentDetailsBtn.addEventListener('click', function() {
            hideModal(paymentModal); // Hide the first modal

            // Update dummy data in the payment details modal based on selection
            document.getElementById('selectedPaymentMethodDisplay').textContent = `Payment Method: ${selectedMethod}`;
            document.getElementById('paymentAmountDisplay').textContent = `Amount: ${formatTaka(selectedAmount)}`;
            document.getElementById('amountInput').value = formatTaka(selectedAmount); // Update the readonly amount input

            showModal(paymentDetailsModal); // Show the second modal
        });
    }

    // Event listeners for closing the second modal
    if (closePaymentDetailsModalBtn) {
        closePaymentDetailsModalBtn.addEventListener('click', function() {
            hideModal(paymentDetailsModal);
        });
    }
    if (cancelPaymentDetailsModalBtn) {
        cancelPaymentDetailsModalBtn.addEventListener('click', function() {
            hideModal(paymentDetailsModal);
        });
    }
    // Optional: Close second modal when clicking outside of it
    if (paymentDetailsModal) {
        paymentDetailsModal.addEventListener('click', function(event) {
            if (event.target === paymentDetailsModal) {
                hideModal(paymentDetailsModal);
            }
        });
    }

    // Event listener for "Back" button in the second modal
    if (backToPaymentSetupBtn) {
        backToPaymentSetupBtn.addEventListener('click', function() {
            hideModal(paymentDetailsModal); // Hide the second modal
            showModal(paymentModal); // Show the first modal again
        });
    }

    // Event listener for "Verify Payment" button to process actual payment
    if (verifyPaymentBtn) {
        verifyPaymentBtn.addEventListener('click', async function() {
            const paymentReference = document.getElementById('mobileNumber').value;
            
            if (!paymentReference.trim()) {
                alert('Please enter mobile number for payment reference');
                return;
            }

            verifyPaymentBtn.disabled = true;
            verifyPaymentBtn.textContent = 'Processing...';

            try {
                const paymentData = {
                    amount: selectedAmount,
                    paymentType: selectedPaymentType,
                    paymentMethod: selectedMethod,
                    paymentReference: paymentReference
                };

                const response = await fetchWithAuth('/api/student/pay', {
                    method: 'POST',
                    body: JSON.stringify(paymentData)
                });

                if (!response.ok) {
                    const errorText = await response.text();
                    throw new Error(errorText);
                }

                const result = await response.json();
                
                hideModal(paymentDetailsModal); // Hide the payment details modal

                // Update payment status modal with real data
                document.getElementById('transactionIdDisplay').textContent = `Transaction ID: ${result.transactionId}`;
                document.getElementById('amountPaidDisplay').textContent = `Amount Paid: ${formatTaka(selectedAmount)}`;
                document.getElementById('paymentMethodStatusDisplay').textContent = `Payment Method: ${selectedMethod}`;

                showModal(paymentStatusModal); // Show the payment status modal

            } catch (error) {
                alert(`Payment failed: ${error.message}`);
            } finally {
                verifyPaymentBtn.disabled = false;
                verifyPaymentBtn.textContent = 'Verify Payment';
            }
        });
    }

    // Event listeners for closing the Payment Status Modal
    if (closePaymentStatusModalBtn) {
        closePaymentStatusModalBtn.addEventListener('click', function() {
            hideModal(paymentStatusModal);
            // Refresh the page to show updated dues
            window.location.reload();
        });
    }
    if (goToDashboardBtn) {
        goToDashboardBtn.addEventListener('click', function() {
            hideModal(paymentStatusModal);
            // Navigate to dashboard
            window.location.href = 'studentdashboard.html';
        });
    }
    // Optional: Close payment status modal when clicking outside of it
    if (paymentStatusModal) {
        paymentStatusModal.addEventListener('click', function(event) {
            if (event.target === paymentStatusModal) {
                hideModal(paymentStatusModal);
                window.location.reload();
            }
        });
    }

    // Event listeners for payment method buttons to update selectedMethod
    paymentMethodButtons.forEach(button => {
        button.addEventListener('click', function() {
            selectedMethod = this.dataset.paymentMethod.toUpperCase();
            // Remove selected class from all buttons
            paymentMethodButtons.forEach(btn => btn.classList.remove('payment-method-selected'));
            // Add selected class to the clicked button
            this.classList.add('payment-method-selected');
        });
    });

    // Event listeners for payment option radio buttons to update selectedAmount
    paymentOptionRadios.forEach(radio => {
        radio.addEventListener('change', function() {
            selectedAmount = parseInt(this.dataset.amount);
            selectedPaymentType = this.value.toUpperCase();
        });
    });

    // Set initial selected method visual feedback on load
    const initialSelectedMethodButton = document.querySelector(`[data-payment-method="${selectedMethod.toLowerCase()}"]`);
    if (initialSelectedMethodButton) {
        initialSelectedMethodButton.classList.add('payment-method-selected');
    }
});

// Load dues data when page loads
document.addEventListener('DOMContentLoaded', async () => {
    enforceAuth();
    
    try {
        const response = await fetchWithAuth('/api/student/dues');
        if (!response.ok) throw new Error('Could not fetch dues information.');
        
        const dues = await response.json();
        
        // Calculate total late fine for display
        const totalLateFine = (dues.semesterLateFine || 0) + (dues.hallLateFine || 0);

        // Populate the dues summary in modal
        document.getElementById('semester-fee').textContent = `৳ ${dues.semesterFee.toFixed(2)}`;
        document.getElementById('hall-fee').textContent = `৳ ${dues.hallFee.toFixed(2)}`;
        document.getElementById('late-fine').textContent = `৳ ${totalLateFine.toFixed(2)}`;
        document.getElementById('total-payable').textContent = `৳ ${dues.totalPayable.toFixed(2)}`;
        
        // Update payment options with real amounts from API
        const semesterTotal = dues.semesterFee + (dues.semesterLateFine || 0);
        const hallTotal = dues.hallFee + (dues.hallLateFine || 0);
        const bothTotal = dues.totalPayable;
        
        // Update radio button values and display amounts
        const semesterOption = document.querySelector('input[value="semester"]');
        const hallOption = document.querySelector('input[value="hall"]');
        const bothOption = document.querySelector('input[value="both"]');
        
        if (semesterOption) {
            semesterOption.setAttribute('data-amount', semesterTotal);
            semesterOption.nextElementSibling.nextElementSibling.textContent = `৳ ${semesterTotal.toFixed(2)}`;
        }
        
        if (hallOption) {
            hallOption.setAttribute('data-amount', hallTotal);
            hallOption.nextElementSibling.nextElementSibling.textContent = `৳ ${hallTotal.toFixed(2)}`;
        }
        
        if (bothOption) {
            bothOption.setAttribute('data-amount', bothTotal);
            bothOption.nextElementSibling.nextElementSibling.textContent = `৳ ${bothTotal.toFixed(2)}`;
            // Update the default selected amount
            selectedAmount = bothTotal;
        }
        
    } catch(error) {
        console.error("Error loading dues:", error);
        // Show error on page if needed
        document.getElementById('total-payable').textContent = `Error`;
    }
});
