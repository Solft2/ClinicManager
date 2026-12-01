package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import enums.Perfil;
import exceptions.LoginInvalidoException;
import model.Usuario;

public class UsuarioRepository {

    private List<Usuario> usuarios = new ArrayList<>();

    private final String arquivo = "dados/usuarios.txt";

    public UsuarioRepository() {
        carregarArquivo();

        // se não tiver nenhum usuario cria um admin padrao, pq senao
        // na primeira vez ninguém ia conseguir entrar no sistema
        if (usuarios.isEmpty()) {
            usuarios.add(new Usuario("admin", "admin123", Perfil.ADMINISTRADOR));
            salvar();
            System.out.println("Usuário padrão criado: login admin, senha admin123");
        }
    }

    // CADASTRAR
    public boolean cadastrar(Usuario usuario) {

        if (buscarPorLogin(usuario.getLogin()) != null) {
            return false;
        }

        usuarios.add(usuario);
        salvar();
        return true;
    }

    // LISTAR
    public List<Usuario> listarTodos() {
        return new ArrayList<>(usuarios);
    }

    // BUSCAR
    public Usuario buscarPorLogin(String login) {

        for (Usuario u : usuarios) {
            if (u.getLogin().equalsIgnoreCase(login)) {
                return u;
            }
        }

        return null;
    }

    // LOGIN
    // salva o arquivo mesmo quando erra a senha, pq as tentativas erradas
    // tem que ficar guardadas (senao era so fechar e abrir o programa de novo)
    public Usuario autenticar(String login, String senha) {

        Usuario usuario = buscarPorLogin(login);

        if (usuario == null) {
            throw new LoginInvalidoException("Login ou senha inválidos.");
        }

        try {
            usuario.autenticar(senha);
        } finally {
            salvar();
        }

        return usuario;
    }

    // SALVAR NO ARQUIVO
    // publico pq o menu chama depois de desbloquear um usuario
   public void salvar() {

    File pasta = new File("dados");

    if (!pasta.exists()) {
        pasta.mkdirs();
    }

    try (BufferedWriter escritor =
            new BufferedWriter(new FileWriter(arquivo))) {

        for (Usuario u : usuarios) {

            String linha = u.getLogin() + ";" +
                    u.getSenha() + ";" +
                    u.getPerfil() + ";" +
                    u.isBloqueado() + ";" +
                    u.getTentativasErradas() + ";" +
                    (u.getRegistroProfissional() == null
                            ? ""
                            : u.getRegistroProfissional());

            escritor.write(linha);
            escritor.newLine();
        }

    } catch (IOException e) {
        System.out.println("Erro ao salvar usuários: " + e.getMessage());
    }
}

    // CARREGAR DO ARQUIVO
 private void carregarArquivo() {

    File arquivoDados = new File(arquivo);

    if (!arquivoDados.exists()) {
        return;
    }

    try (BufferedReader leitor =
            new BufferedReader(new FileReader(arquivo))) {

        String linha;

        while ((linha = leitor.readLine()) != null) {

            String[] dados = linha.split(";", -1);

            // Aceita o formato antigo (5 campos) e o novo (6 campos)
            if (dados.length != 5 && dados.length != 6) {
                continue;
            }

            try {
                String registroProfissional = null;

                if (dados.length == 6 && !dados[5].isBlank()) {
                    registroProfissional = dados[5];
                }

                Usuario usuario = new Usuario(
                        dados[0],
                        dados[1],
                        Perfil.valueOf(dados[2]),
                        Boolean.parseBoolean(dados[3]),
                        Integer.parseInt(dados[4]),
                        registroProfissional
                );

                usuarios.add(usuario);

            } catch (RuntimeException e) {
                System.out.println(
                    "Usuário ignorado no arquivo: " + linha);
            }
        }

    } catch (IOException e) {
        System.out.println("Erro ao carregar usuários: " + e.getMessage());
    }
}
}
