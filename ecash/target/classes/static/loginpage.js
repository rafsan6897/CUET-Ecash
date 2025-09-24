const loginForm = document.getElementById('mainform');
const emailInput = document.getElementById('email');
const passwordInput = document.getElementById('password');
const roleInputs = document.getElementsByName('role');

// ডাইনামিকভাবে মেসেজ বক্স বানানো
let messageBox = document.createElement('div');
messageBox.className = "mt-4 p-3 rounded-md text-white hidden";
document.querySelector('.container').appendChild(messageBox);

// ফর্ম সাবমিট ইভেন্ট
loginForm.addEventListener('submit', async function(event) {
    event.preventDefault();

    const email = emailInput.value.trim();
    const password = passwordInput.value.trim();
    let selectedRole = '';
    for (const radio of roleInputs) {
        if (radio.checked) {
            selectedRole = radio.value;
            break;
        }
    }

    // --- Validation ---
    if (!email || !password || !selectedRole) {
        showMessage('Please fill in all fields.', 'bg-red-500');
        return;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
        showMessage('Please enter a valid email.', 'bg-red-500');
        return;
    }

    if (password.length < 6) {
        showMessage('Password must be at least 6 characters long.', 'bg-red-500');
        return;
    }

    // --- Authenticate with backend ---
    try {
        showMessage('Logging in...', 'bg-blue-500');
        
        console.log('Attempting login for:', email); // Debug log
        
        const response = await fetch('/api/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                email: email,
                password: password
            })
        });

        console.log('Login API response:', response); // Debug log

        if (response.ok) {
            const data = await response.json();
            console.log('Login successful, data:', data); // Debug log
            
            // Store authentication data
            localStorage.setItem('token', data.jwt);
            localStorage.setItem('userRole', data.role);
            localStorage.setItem('userName', data.name);
            localStorage.setItem('userEmail', email);

            // Validate role matches selection
            if (data.role.toLowerCase() !== selectedRole.toLowerCase()) {
                showMessage('Selected role does not match your account role. You will be redirected to the correct dashboard.', 'bg-yellow-500');
            } else {
                showMessage('Login successful! Redirecting...', 'bg-green-500');
            }

            // Redirect based on actual user role from backend
            let redirectUrl = '';
            if (data.role === 'Student') redirectUrl = 'studentdashboard.html';
            else if (data.role === 'Officer') redirectUrl = 'hallofficerdashboard.html';
            else if (data.role === 'Admin') redirectUrl = 'admindashboard.html';
            
            if (redirectUrl) {
                setTimeout(() => {
                    window.location.href = redirectUrl;
                }, 1000);
            } else {
                showMessage('Unknown user role: ' + data.role, 'bg-red-500');
            }
        } else {
            const errorText = await response.text();
            console.error('Login failed:', errorText); // Debug log
            showMessage('Login failed: ' + errorText, 'bg-red-500');
        }
    } catch (error) {
        console.error('Login error:', error); // Debug log
        showMessage('Login error: ' + error.message, 'bg-red-500');
    }
});

// মেসেজ দেখানোর ফাংশন
function showMessage(message, bgClass) {
    messageBox.textContent = message;
    messageBox.className = `mt-4 p-3 rounded-md text-white ${bgClass}`;
    messageBox.classList.remove('hidden');
}
