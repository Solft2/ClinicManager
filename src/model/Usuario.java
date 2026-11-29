package model;

import enums.Perfil;
import exceptions.LoginInvalidoException;
import exceptions.RegraNegocioException;

public class Usuario {

    private String login;
    private String senha;
    private Perfil perfil;
    private boolean bloqueado;
    private int tentativasErradas;

    // construtor pra quando cadastra um usuario novo
    public Usuario(String login, String senha, Perfil perfil) {
        this(login, senha, perfil, false, 0);
    }

    // esse aqui é o que o repository usa pra carregar do arquivo,
    // pq la ja vem se ta bloqueado e quantas vezes errou a senha
    public Usuario(String login, String senha, Perfil perfil,
                   boolean bloqueado, int tentativasErradas) {

        if (login == null || login.trim().isEmpty()) {
            throw new RegraNegocioException("O login não pode ser vazio.");
        }

        // nao pode ter ; pq é o separador do arquivo txt
        if (login.contains(";") || senha.contains(";")) {
            throw new RegraNegocioException("Login e senha não podem ter ';'.");
        }

        if (senha.length() < 6) {
            throw new RegraNegocioException("A senha precisa ter pelo menos 6 caracteres.");
        }

        if (perfil == null) {
            throw new RegraNegocioException("O usuário precisa ter um perfil.");
        }

        this.login = login;
        this.senha = senha;
        this.perfil = perfil;
        this.bloqueado = bloqueado;
        this.tentativasErradas = tentativasErradas;
    }

    public String getLogin() {
        return login;
    }

    public String getSenha() {
        return senha;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    public int getTentativasErradas() {
        return tentativasErradas;
    }

    // serve pra ver as permissoes no menu, o admin pode tudo
    // e a recepcionista nao mexe em profissionais nem em usuarios
    public boolean isAdministrador() {
        return perfil == Perfil.ADMINISTRADOR;
    }

    // se errar a senha 3 vezes a conta bloqueia
    public void autenticar(String senhaDigitada) {

        if (bloqueado) {
            throw new LoginInvalidoException(
                "Conta bloqueada. Peça para um administrador desbloquear.");
        }

        if (senha.equals(senhaDigitada)) {
            tentativasErradas = 0;
            return;
        }

        tentativasErradas++;

        if (tentativasErradas >= 3) {
            bloqueado = true;
            throw new LoginInvalidoException(
                "Senha errada 3 vezes. A conta foi bloqueada.");
        }

        throw new LoginInvalidoException(
            "Login ou senha inválidos. Tentativas restantes: " + (3 - tentativasErradas));
    }

    // so o admin chama isso (no menu de usuarios)
    public void desbloquear() {
        bloqueado = false;
        tentativasErradas = 0;
    }
}
