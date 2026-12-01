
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
    private String registroProfissional;

    // Construtor para usuários que não são profissionais
    public Usuario(String login, String senha, Perfil perfil) {
        this(login, senha, perfil, false, 0, null);
    }

    // Construtor para cadastrar um profissional
    public Usuario(String login, String senha, Perfil perfil,
                   String registroProfissional) {
        this(login, senha, perfil, false, 0, registroProfissional);
    }

    // Construtor utilizado pelo repository ao carregar o arquivo
    public Usuario(String login, String senha, Perfil perfil,
                   boolean bloqueado, int tentativasErradas) {
        this(login, senha, perfil, bloqueado, tentativasErradas, null);
    }

    // Construtor completo
    public Usuario(String login, String senha, Perfil perfil,
                   boolean bloqueado, int tentativasErradas,
                   String registroProfissional) {

        if (login == null || login.trim().isEmpty()) {
            throw new RegraNegocioException("O login não pode ser vazio.");
        }

        if (login.contains(";") || senha.contains(";")) {
            throw new RegraNegocioException("Login e senha não podem ter ';'.");
        }

        if (senha.length() < 6) {
            throw new RegraNegocioException(
                "A senha precisa ter pelo menos 6 caracteres.");
        }

        if (perfil == null) {
            throw new RegraNegocioException("O usuário precisa ter um perfil.");
        }

        if (perfil == Perfil.PROFISSIONAL) {
            if (registroProfissional == null
                    || registroProfissional.trim().isEmpty()) {
                throw new RegraNegocioException(
                    "O profissional precisa ter um registro profissional.");
            }

            if (registroProfissional.contains(";")) {
                throw new RegraNegocioException(
                    "O registro profissional não pode conter ';'.");
            }
        } else if (registroProfissional != null
                && !registroProfissional.trim().isEmpty()) {
            throw new RegraNegocioException(
                "Somente usuários profissionais podem ter registro profissional.");
        }

        this.login = login;
        this.senha = senha;
        this.perfil = perfil;
        this.bloqueado = bloqueado;
        this.tentativasErradas = tentativasErradas;
        this.registroProfissional = registroProfissional;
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

    public String getRegistroProfissional() {
        return registroProfissional;
    }

    public boolean isAdministrador() {
        return perfil == Perfil.ADMINISTRADOR;
    }

    public boolean isProfissional() {
        return perfil == Perfil.PROFISSIONAL;
    }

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
            "Login ou senha inválidos. Tentativas restantes: "
            + (3 - tentativasErradas));
    }

    public void desbloquear() {
        bloqueado = false;
        tentativasErradas = 0;
    }
}
