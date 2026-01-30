const API_BASE = "http://localhost:8080/api";

$(document).ready(function() {
    // Clear any existing session
    sessionStorage.clear();
    
    $('#loginForm').submit(function(e) {
        e.preventDefault();
        login();
    });
});

function login() {
    const username = $('#username').val();
    const password = $('#password').val();
    
    $.ajax({
        url: `${API_BASE}/auth/login`,
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({ username, password }),
        success: function(response) {
            // Store user data in session
            sessionStorage.setItem('userId', response.userId);
            sessionStorage.setItem('username', response.username);
            sessionStorage.setItem('fullName', response.fullName);
            sessionStorage.setItem('role', response.role);
            sessionStorage.setItem('email', response.email);
            sessionStorage.setItem('department', response.department);
            
            // Redirect based on role
            if (response.role === 'ADMIN') {
                window.location.href = '/admin';
            } else {
                window.location.href = '/worker';
            }
        },
        error: function(xhr) {
            const errorMsg = xhr.responseText || 'Login failed. Please try again.';
            $('#errorMessage').html('<i class="fas fa-exclamation-circle"></i>' + errorMsg).show();
        }
    });
}
