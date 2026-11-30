import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Main {
    public static void main(String[] args) throws IOException {
        PacienteRepository repo = new PacienteRepository();
        System.out.println("Repositório inicializado com sucesso. Total: " + repo.listarTodos().size());
    }
}

class Paciente {
    private String nome;
    private String telefone;
    private String email;
    private String prontuario;
    private String dataNascimento;
    private String endereco;

    public Paciente(String nome, String telefone, String email, String prontuario, String dataNascimento, String endereco) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.prontuario = prontuario;
        this.dataNascimento = dataNascimento;
        this.endereco = endereco;
    }

    public void atualizarDadosPaciente(String nome, String telefone, String email, String dataNascimento, String endereco) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.dataNascimento = dataNascimento;
        this.endereco = endereco;
    }

    public String getNome() { return nome; }
    public String getTelefone() { return telefone; }
    public String getEmail() { return email; }
    public String getProntuario() { return prontuario; }
    public String getDataNascimento() { return dataNascimento; }
    public String getEndereco() { return endereco; }
}

class PacienteRepository {
    private final List<Paciente> pacientes = new ArrayList<>();
    private final Path arquivo = Path.of("dados", "pacientes.txt");

    public PacienteRepository() throws IOException {
        Files.createDirectories(arquivo.getParent());
        if (!Files.exists(arquivo)) {
            Files.createFile(arquivo);
        }
        carregarArquivo();
    }

    public boolean cadastrar(Paciente paciente) throws IOException {
        Objects.requireNonNull(paciente, "O paciente não pode ser nulo.");
        if (buscarPorProntuario(paciente.getProntuario()) != null) {
            return false;
        }
        pacientes.add(paciente);
        try {
            salvarArquivo();
        } catch (IOException e) {
            pacientes.remove(paciente);
            throw e;
        }
        return true;
    }

    public List<Paciente> listarTodos() {
        return new ArrayList<>(pacientes);
    }

    public Paciente buscarPorProntuario(String prontuario) {
        if (prontuario == null) {
            return null;
        }
        for (Paciente paciente : pacientes) {
            if (prontuario.equals(paciente.getProntuario())) {
                return paciente;
            }
        }
        return null;
    }

    public boolean atualizar(String prontuario, Paciente novosDados) throws IOException {
        Objects.requireNonNull(novosDados, "Os novos dados do paciente não podem ser nulos.");
        Paciente paciente = buscarPorProntuario(prontuario);
        if (paciente == null) {
            return false;
        }
        Paciente dadosAntigos = new Paciente(
                paciente.getNome(),
                paciente.getTelefone(),
                paciente.getEmail(),
                paciente.getProntuario(),
                paciente.getDataNascimento(),
                paciente.getEndereco()
        );
        paciente.atualizarDadosPaciente(
                novosDados.getNome(),
                novosDados.getTelefone(),
                novosDados.getEmail(),
                novosDados.getDataNascimento(),
                novosDados.getEndereco()
        );
        try {
            salvarArquivo();
        } catch (IOException e) {
            paciente.atualizarDadosPaciente(
                    dadosAntigos.getNome(),
                    dadosAntigos.getTelefone(),
                    dadosAntigos.getEmail(),
                    dadosAntigos.getDataNascimento(),
                    dadosAntigos.getEndereco()
            );
            throw e;
        }
        return true;
    }

    public boolean remover(String prontuario) throws IOException {
        Paciente paciente = buscarPorProntuario(prontuario);
        if (paciente == null) {
            return false;
        }
        int indice = pacientes.indexOf(paciente);
        pacientes.remove(paciente);
        try {
            salvarArquivo();
        } catch (IOException e) {
            pacientes.add(indice, paciente);
            throw e;
        }
        return true;
    }

    private void salvarArquivo() throws IOException {
        try (var escritor = Files.newBufferedWriter(arquivo, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Paciente paciente : pacientes) {
                String linha = String.join(";",
                        sanitizarCampo(paciente.getNome()),
                        sanitizarCampo(paciente.getProntuario()),
                        sanitizarCampo(paciente.getTelefone()),
                        sanitizarCampo(paciente.getEmail()),
                        sanitizarCampo(paciente.getDataNascimento()),
                        sanitizarCampo(paciente.getEndereco())
                );
                escritor.write(linha);
                escritor.newLine();
            }
        }
    }

    private void carregarArquivo() throws IOException {
        pacientes.clear();
        try (var leitor = Files.newBufferedReader(arquivo)) {
            String linha;
            int numeroLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (linha.isBlank()) {
                    continue;
                }
                String[] dados = linha.split(";", -1);
                if (dados.length != 6) {
                    throw new IOException("Dados inválidos na linha " + numeroLinha);
                }
                Paciente paciente = new Paciente(
                        dados[0],
                        dados[2],
                        dados[3],
                        dados[1],
                        dados[4],
                        dados[5]
                );
                pacientes.add(paciente);
            }
        }
    }

    private String sanitizarCampo(String valor) {
        return valor == null ? "" : valor.replace(";", ",");
    }
}
