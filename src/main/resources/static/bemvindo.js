window.onload = function() {
    const nome = localStorage.getItem('nomeUsuario');
    const role = localStorage.getItem('roleUsuario');

    if (!nome) {
        alert('Acesso negado. Por favor, faça o login.');
        window.location.href = 'login.html';
        return;
    }

    document.getElementById('displayNome').textContent = nome;
    document.getElementById('displayRole').textContent = role;
};

function sair() {
    localStorage.clear();
    window.location.href = 'login.html';
}