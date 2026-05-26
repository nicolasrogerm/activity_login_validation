const API_URL = "http://localhost:8080/api/usuario";

document.getElementById('formLogin').addEventListener('submit', async function(event) {
    event.preventDefault();

    const email = document.getElementById('login-email').value;
    const senha = document.getElementById('login-senha').value;

    try {
        const response = await fetch(`${API_URL}/login`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, senha })
        });

        const dados = await response.json();

        if (response.ok) {
            localStorage.setItem('nomeUsuario', dados.nome);
            localStorage.setItem('roleUsuario', dados.role);

            // Redireciona estritamente para a página correta
            window.location.href = 'bemvindo.html';
        } else {
            alert(dados.erro || Object.values(dados).join("\n"));
        }
    } catch (error) {
        alert('Erro ao conectar com o servidor. O back-end está rodando?');
    }
});