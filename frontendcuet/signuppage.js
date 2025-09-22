 document.getElementById('signup-form').addEventListener('submit', async function(event) {
    event.preventDefault();
    const formData = new FormData(event.target);
    const data = Object.fromEntries(formData.entries());

    // Convert string numbers to integers
    data.batch = parseInt(data.batch, 10);
    data.currentSemester = parseInt(data.currentSemester, 10);
    data.hallId = parseInt(data.hallId, 10);

    // Validation checks
    if (!data.hallId || data.hallId <= 0) {
        alert("Please select a valid hall!");
        return;
    }

    if (!data.batch || data.batch <= 0) {
        alert("Please enter a valid batch number!");
        return;
    }

    if (!data.currentSemester || data.currentSemester <= 0) {
        alert("Please enter a valid current semester!");
        return;
    }

    // Password validation
    if (data.password !== data.confirmPassword) {
        alert("Passwords do not match!");
        return;
    }

    // Remove confirmPassword from data before sending
    delete data.confirmPassword;
    
    const button = event.target.querySelector('button[type="submit"]');
    button.disabled = true;
    button.textContent = 'Creating Account...';

    console.log('Sending signup data:', data); // Debug log

    try {
        const response = await fetch('http://localhost:8080/api/auth/signup/student', {
            method: 'POST',
            headers: { 
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(data)
        });

        if (!response.ok) {
            const errorText = await response.text();
            console.error('Signup error response:', errorText);
            
            try {
                const errorJson = JSON.parse(errorText);
                if (typeof errorJson === 'object') {
                    const errorMessages = Object.values(errorJson).join('\n');
                    throw new Error(errorMessages);
                } else {
                    throw new Error(errorText);
                }
            } catch (parseError) {
                throw new Error(errorText);
            }
        }
        
        const resultText = await response.text();
        alert('Account created successfully! Please log in.');
        window.location.href = 'loginpage.html';

    } catch (error) {
        console.error('Signup failed:', error);
        alert('Signup failed: ' + error.message);
        button.disabled = false;
        button.textContent = 'Create Account';
    }
});