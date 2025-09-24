document.getElementById('mainform').addEventListener('submit', async function(event) {
    event.preventDefault();
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const button = document.getElementById('login');
    button.disabled = true;
    button.textContent = 'Logging in...';

    try {
        const response = await fetch('http://localhost:8080/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });

        if (!response.ok) {
            throw new Error('Invalid credentials');
        }

        const data = await response.json();
        localStorage.setItem('token', data.jwt);
        localStorage.setItem('userRole', data.role);
        localStorage.setItem('userName', data.name);
        localStorage.setItem('userEmail', email); // Store the email used for login

        switch(data.role) {
            case 'Student': window.location.href = 'studentdashboard.html'; break;
            case 'Admin': window.location.href = 'admindashboard.html'; break;
            case 'Officer': window.location.href = 'hallofficerdashboard.html'; break;
            default: throw new Error('Unknown role.');
        }
    } catch (error) {
        alert('Login failed: ' + error.message);
        button.disabled = false;
        button.textContent = 'Login';
    }
});
