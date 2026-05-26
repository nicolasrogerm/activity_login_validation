const API_URL = "http://localhost:8080/api/usuario";

document.getElementById('formCadastro').addEventListener('submit', async function(event) {
    event.preventDefault();

    const nome = document.getElementById('cad-nome').value;
    const email = document.getElementById('cad-email').value;
    const senha = document.getElementById('cad-senha').value;
    const role = document.getElementById('cad-role').value;

    try {
        const response = await fetch(`${API_URL}/cadastro`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ nome, email, senha, role })
        });

        const dados = await response.json();

        if (response.ok) {
            alert('Cadastro realizado com sucesso!');
            window.location.href = 'login.html';
        } else {
            alert(dados.erro || Object.values(dados).join("\n"));
        }
    } catch (error) {
        alert('Erro ao conectar com o servidor.');
    }
});