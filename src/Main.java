
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import model.Paciente;
import model.Agenda;
import model.Consulta;
import model.HoraAtendimento;
import model.ProfissionalSaude;
import model.Medico;
import model.Enfermeiro;
import model.TipoAtendimento;
import model.Usuario;
import enums.Perfil;
import enums.StatusConsultas;
import exceptions.AtendimentoInvalidoException;
import exceptions.ConflitoHorarioException;
import exceptions.LoginInvalidoException;
import exceptions.RegraNegocioException;
import exceptions.DadoInvalidoException;

import repository.ConsultaRepository;
import repository.PacienteRepository;
import repository.AgendaRepository;
import repository.ProfissionalSaudeRepository;
import repository.UsuarioRepository;

public class Main {

    public static void main(String[] args) {

        try {
            Scanner scanner = new Scanner(System.in);

            PacienteRepository pacienteRepository = new PacienteRepository();
            ProfissionalSaudeRepository profissionalRepository =
                    new ProfissionalSaudeRepository();
            AgendaRepository agendaRepository = new AgendaRepository();

            Map<String, Agenda> agendas =
                    agendaRepository.carregar(profissionalRepository);

            ConsultaRepository consultaRepository = new ConsultaRepository(
                  pacienteRepository,
                  profissionalRepository,
                  agendaRepository,
                  agendas
                );

            UsuarioRepository usuarioRepository = new UsuarioRepository();

            // so entra no menu depois de logar
            Usuario usuarioLogado = fazerLogin(scanner, usuarioRepository);

            if (usuarioLogado == null) {
                System.out.println("Encerrando o sistema...");
                return;
            }

            ProfissionalSaude profissionalLogado = buscarProfissionalLogado(usuarioLogado, profissionalRepository);

            if (usuarioLogado.isProfissional() && profissionalLogado == null) {
                return;
            }
            int opcao;
        

            do {
                System.out.println("\n===== CLINIC MANAGER =====");
                System.out.println("Logado como: " + usuarioLogado.getLogin()
                        + " (" + usuarioLogado.getPerfil() + ")");

                    if (usuarioLogado.isProfissional()) {
                        System.out.println("1 - Consultar minha agenda");
                        System.out.println("2 - Consultar minhas consultas");
                        System.out.println("3 - Trocar de usuário");
                        System.out.println("0 - Sair");

                    } else {
                        System.out.println("1 - Gerenciar pacientes");
                        System.out.println("2 - Gerenciar profissionais");
                        System.out.println("3 - Gerenciar agendas");
                        System.out.println("4 - Gerenciar consultas");
    
                    if (usuarioLogado.isAdministrador()) {    
                        System.out.println("5 - Gerenciar usuários");    
                        }    
                        System.out.println("6 - Trocar de usuário");
                        System.out.println("0 - Sair");
                    }

                opcao = lerInteiro(scanner);
                if (usuarioLogado.isProfissional()) {
                    switch (opcao) {
                        case 1:
                            Agenda agendaProfissional = agendas.get(
                                    profissionalLogado.getRegistroDoProfissional());

                            if (agendaProfissional == null) {
                                System.out.println("Você ainda não possui uma agenda cadastrada.");
                            } else {
                                listarHorariosAgendaProfissional(agendaProfissional);
                            }
                            break;

                        case 2:
                            menuConsultasProfissional(
                                    scanner,
                                    consultaRepository,
                                    profissionalLogado);
                            break;

                        case 3:
                            usuarioLogado = fazerLogin(scanner, usuarioRepository);

                            if (usuarioLogado == null) {
                                opcao = 0;
                            } else {
                                profissionalLogado = buscarProfissionalLogado(
                                        usuarioLogado, profissionalRepository);

                                if (usuarioLogado.isProfissional() && profissionalLogado == null) {
                                    opcao = 0;
                                }
                            }
                            break;

                        case 0:
                            System.out.println("Encerrando o sistema...");
                            break;

                        default:
                            System.out.println("Opção inválida!");
                    }

                    continue;
                }
                switch (opcao) {

                    case 1:
                        menuPacientes(scanner, pacienteRepository, consultaRepository);
                        break;

                    case 2:
                        menuProfissionais(scanner, profissionalRepository,
                                consultaRepository, usuarioLogado);
                        break;

                    case 3:
                        menuAgendas(
                            scanner,
                            profissionalRepository,
                            agendaRepository,
                            agendas
                        );
                        break;
                    case 4:
                        menuConsultas(
                            scanner,
                            pacienteRepository,
                            profissionalRepository,
                            agendaRepository,
                            consultaRepository,
                            agendas
                        );
                        break;
                    case 5:
                        // so admin mexe nos usuarios
                        if (!usuarioLogado.isAdministrador()) {
                            System.out.println("Acesso negado: apenas administradores.");
                            break;
                        }
                        menuUsuarios(scanner, usuarioRepository, profissionalRepository);
                        break;

                    case 6:
                        // Permite trocar de usuário sem encerrar o sistema
                        usuarioLogado = fazerLogin(scanner, usuarioRepository);

                        if (usuarioLogado == null) {
                            opcao = 0;
                            System.out.println("Encerrando o sistema...");
                        } else {
                            profissionalLogado = buscarProfissionalLogado(
                                    usuarioLogado, profissionalRepository);

                            if (usuarioLogado.isProfissional() && profissionalLogado == null) {
                                opcao = 0;
                            }
                        }
                        break;

                    case 0:
                        System.out.println("Encerrando o sistema...");
                        break;

                    default:
                        System.out.println("Opção inválida!");
                }

            } while (opcao != 0);

            scanner.close();

        } catch (IOException e) {
            System.out.println("Erro ao iniciar o sistema: " + e.getMessage());
        }
    }
    private static int lerInteiro(Scanner scanner) {

        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ==========================================
    // LOGIN E USUARIOS
    // ==========================================

    // fica pedindo login ate acertar. se deixar o login em branco
    // retorna null, ai o programa fecha
    private static Usuario fazerLogin(
            Scanner scanner,
            UsuarioRepository usuarioRepository) {

        while (true) {
            System.out.println("\n===== LOGIN =====");
            System.out.print("Login (em branco para sair): ");
            String login = scanner.nextLine();

            if (login.trim().isEmpty()) {
                return null;
            }

            System.out.print("Senha: ");
            String senha = scanner.nextLine();

            try {
                Usuario usuario = usuarioRepository.autenticar(login, senha);
                System.out.println("Bem-vindo(a), " + usuario.getLogin() + "!");
                return usuario;
            } catch (LoginInvalidoException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static void menuUsuarios(
            Scanner scanner,
            UsuarioRepository usuarioRepository,
            ProfissionalSaudeRepository profissionalRepository) {

        int opcao;

        do {
            System.out.println("\n===== GERENCIAR USUÁRIOS =====");
            System.out.println("1 - Cadastrar usuário");
            System.out.println("2 - Listar usuários");
            System.out.println("3 - Desbloquear usuário");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro(scanner);

            switch (opcao) {
                case 1:
                    cadastrarUsuario(scanner, usuarioRepository,profissionalRepository);
                    break;

                case 2:
                    listarUsuarios(usuarioRepository);
                    break;

                case 3:
                    desbloquearUsuario(scanner, usuarioRepository);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao != 0);
    }

    private static void cadastrarUsuario(
            Scanner scanner,
            UsuarioRepository usuarioRepository,
            ProfissionalSaudeRepository profissionalRepository) {

        System.out.println("\n--- CADASTRAR USUÁRIO ---");

        System.out.print("Login: ");
        String login = scanner.nextLine();

        System.out.print("Senha (mínimo 6 caracteres): ");
        String senha = scanner.nextLine();

        System.out.println("1 - ADMINISTRADOR");
        System.out.println("2 - RECEPCIONISTA");
        System.out.println("3 - PROFISSIONAL");
        System.out.print("Perfil: ");
        int opcaoPerfil = lerInteiro(scanner);

        Perfil perfil;

        if (opcaoPerfil == 1) {   
            perfil = Perfil.ADMINISTRADOR;
        } else if (opcaoPerfil == 2) { 
            perfil = Perfil.RECEPCIONISTA;
        } else if (opcaoPerfil == 3) {
            perfil = Perfil.PROFISSIONAL;
        } else {
            System.out.println("Opção inválida.");
            return;
        }
         String registroProfissional = null;

        if (perfil == Perfil.PROFISSIONAL) {
            System.out.print("Registro profissional: ");
            registroProfissional = scanner.nextLine();

            ProfissionalSaude profissional =
                    profissionalRepository.buscarPorRegistro(registroProfissional);

            if (profissional == null) {
                System.out.println("Profissional não encontrado.");
                return;
            }

            if (!profissional.getStatus()) {
                System.out.println(
                        "Não é possível vincular um usuário a um profissional inativo.");
                return;
            }
        }

        // o construtor do Usuario ja valida login e senha, por isso o try
        try {
            Usuario novo;
            if (perfil == Perfil.PROFISSIONAL) {
                novo = new Usuario(login, senha, perfil, registroProfissional);
            } else {
                novo = new Usuario(login, senha, perfil);
            }

            if (usuarioRepository.cadastrar(novo)) {
                System.out.println("Usuário cadastrado com sucesso!");
            } else {
                System.out.println("Já existe um usuário com esse login.");
            }
        } catch (RegraNegocioException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void listarUsuarios(UsuarioRepository usuarioRepository) {

        System.out.println("\n--- LISTA DE USUÁRIOS ---");

        for (Usuario u : usuarioRepository.listarTodos()) {
            System.out.println(
                u.getLogin() + " | " + u.getPerfil() + " | " +
                (u.isBloqueado() ? "Bloqueado" : "Ativo")
            );
        }
    }

    private static void desbloquearUsuario(
            Scanner scanner,
            UsuarioRepository usuarioRepository) {

        System.out.print("Login do usuário: ");
        Usuario usuario = usuarioRepository.buscarPorLogin(scanner.nextLine());

        if (usuario == null) {
            System.out.println("Usuário não encontrado.");
            return;
        }
        
        usuario.desbloquear();
        usuarioRepository.salvar();
        System.out.println("Usuário desbloqueado!");
    }

    // ==========================================
    // CRUD DE PACIENTES
    // ==========================================

    private static void menuPacientes(
            Scanner scanner,
            PacienteRepository repository,
            ConsultaRepository consultaRepository) {

        int opcao;

        do {
            System.out.println("\n===== GERENCIAR PACIENTES =====");
            System.out.println("1 - Cadastrar paciente");
            System.out.println("2 - Listar pacientes");
            System.out.println("3 - Buscar paciente");
            System.out.println("4 - Atualizar paciente");
            System.out.println("5 - Remover paciente");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro(scanner);

            switch (opcao) {

                case 1:
                    try {
                        cadastrarPaciente(scanner, repository);
                    } catch (DadoInvalidoException e) {
                        System.out.println(e.getMessage());}
                    break;

                case 2:
                    listarPacientes(repository);
                    break;

                case 3:
                    buscarPaciente(scanner, repository);
                    break;

                case 4:
                    try {
                        atualizarPaciente(scanner, repository);
                    } catch (DadoInvalidoException e) {
                        System.out.println(e.getMessage());}
                 break;

                case 5:
                    removerPaciente(scanner, repository, consultaRepository);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao != 0);
    }

    // CADASTRAR PACIENTE
    private static void cadastrarPaciente(
            Scanner scanner,
            PacienteRepository repository) {

        System.out.println("\n--- CADASTRAR PACIENTE ---");

        System.out.print("Nome: ");
        String nome = scanner.nextLine();

        System.out.print("Telefone: ");
        String telefone = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Prontuário: ");
        String prontuario = scanner.nextLine();

        System.out.print("Data de nascimento: ");
        String dataNascimento = scanner.nextLine();

        System.out.print("Endereço: ");
        String endereco = scanner.nextLine();

        Paciente novoPaciente = new Paciente(
                nome,
                telefone,
                email,
                prontuario,
                dataNascimento,
                endereco
        );

        try {
    if (repository.cadastrar(novoPaciente)) {
        System.out.println("Paciente cadastrado com sucesso!");
    } else {
        System.out.println("Já existe um paciente com esse prontuário.");
    }

} catch (IOException e) {
    System.out.println("Erro ao cadastrar paciente: " + e.getMessage());
}
    }

    // LISTAR PACIENTES
    private static void listarPacientes(
            PacienteRepository repository) {

        System.out.println("\n--- LISTA DE PACIENTES ---");

        List<Paciente> pacientes = repository.listarTodos();

        if (pacientes.isEmpty()) {
            System.out.println("Nenhum paciente cadastrado.");
            return;
        }

        for (Paciente p : pacientes) {

            System.out.println("\n--------------------");
            System.out.println("Nome: " + p.getNome());
            System.out.println("Prontuário: " + p.getProntuario());
            System.out.println("Telefone: " + p.getTelefone());
            System.out.println("Email: " + p.getEmail());
            System.out.println("Nascimento: " + p.getDataNascimento());
            System.out.println("Endereço: " + p.getEndereco());
        }
    }

    // BUSCAR PACIENTE
    private static void buscarPaciente(
            Scanner scanner,
            PacienteRepository repository) {

        System.out.println("\n--- BUSCAR PACIENTE ---");

        System.out.print("Informe o prontuário: ");
        String prontuario = scanner.nextLine();

        Paciente encontrado = repository.buscarPorProntuario(prontuario);

        if (encontrado == null) {
            System.out.println("Paciente não encontrado.");
            return;
        }

        System.out.println("\nNome: " + encontrado.getNome());
        System.out.println("Prontuário: " + encontrado.getProntuario());
        System.out.println("Telefone: " + encontrado.getTelefone());
        System.out.println("Email: " + encontrado.getEmail());
        System.out.println("Nascimento: " + encontrado.getDataNascimento());
        System.out.println("Endereço: " + encontrado.getEndereco());
    }

    // ATUALIZAR PACIENTE
    private static void atualizarPaciente(
            Scanner scanner,
            PacienteRepository repository) {

        System.out.println("\n--- ATUALIZAR PACIENTE ---");

        System.out.print("Informe o prontuário do paciente: ");
        String prontuario = scanner.nextLine();

        Paciente existente = repository.buscarPorProntuario(prontuario);

        if (existente == null) {
            System.out.println("Paciente não encontrado.");
            return;
        }

        System.out.print("Novo nome: ");
        String nome = scanner.nextLine();

        System.out.print("Novo telefone: ");
        String telefone = scanner.nextLine();

        System.out.print("Novo email: ");
        String email = scanner.nextLine();

        System.out.print("Nova data de nascimento: ");
        String dataNascimento = scanner.nextLine();

        System.out.print("Novo endereço: ");
        String endereco = scanner.nextLine();

        Paciente atualizado = new Paciente(
                nome,
                telefone,
                email,
                prontuario,
                dataNascimento,
                endereco
        );

        try {
          if (repository.atualizar(prontuario, atualizado)) {
            System.out.println("Paciente atualizado com sucesso!");
        } else {
        System.out.println("Não foi possível atualizar o paciente.");
        }

} catch (IOException e) {
    System.out.println("Erro ao atualizar paciente: " + e.getMessage());
}
    }

    // REMOVER PACIENTE
    private static void removerPaciente(
            Scanner scanner,
            PacienteRepository repository,
            ConsultaRepository consultaRepository) {

        System.out.println("\n--- REMOVER PACIENTE ---");

        System.out.print("Informe o prontuário: ");
        String prontuario = scanner.nextLine();

        // nao deixa remover se tiver consulta, senao o sistema quebra ao abrir
        if (consultaRepository.pacienteTemConsultas(prontuario)) {
            System.out.println("Não é possível remover: o paciente possui consultas.");
            return;
        }

        System.out.print("Confirma a remoção? (s/n): ");
        String confirmacao = scanner.nextLine();

        if (confirmacao.equalsIgnoreCase("s")) {

      try {
        if (repository.remover(prontuario)) {
            System.out.println("Paciente removido com sucesso!");
        } else {
            System.out.println("Paciente não encontrado.");
        }
    } catch (IOException e) {
        System.out.println("Erro ao remover paciente: " + e.getMessage());
    }

    } else {
    System.out.println("Remoção cancelada.");
    }
            }

    // ==========================================
    // CRUD DE PROFISSIONAIS DE SAÚDE
    // ==========================================

    private static void menuProfissionais(
            Scanner scanner,
            ProfissionalSaudeRepository repository,
            ConsultaRepository consultaRepository,
            Usuario usuarioLogado) {

        int opcao;

        do {
            System.out.println("\n===== GERENCIAR PROFISSIONAIS =====");
            System.out.println("1 - Cadastrar profissional");
            System.out.println("2 - Listar profissionais");
            System.out.println("3 - Buscar profissional");
            System.out.println("4 - Atualizar profissional");
            System.out.println("5 - Remover profissional");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro(scanner);

            switch (opcao) {

                // recepcionista so pode listar e buscar, cadastrar/atualizar/remover
                // é so pro admin. fiz assim pq quem contrata e demite
                // profissional é a administracao, nao a recepcao
                case 1:
                    if (!usuarioLogado.isAdministrador()) {
                        System.out.println("Acesso negado: apenas administradores.");
                        break;}
                    
                    try {
                        cadastrarProfissional(scanner, repository);
                    } catch (DadoInvalidoException e) {
                        System.out.println(e.getMessage());}
                    break;
                    
                case 2:
                    listarProfissionais(repository);
                    break;

                case 3:
                    buscarProfissional(scanner, repository);
                    break;

                case 4:
                    if (!usuarioLogado.isAdministrador()) {
                        System.out.println("Acesso negado: apenas administradores.");
                        break;
                    }
                    try {
                        atualizarProfissional(scanner, repository);
                    } catch (DadoInvalidoException e) {
                        System.out.println(e.getMessage());}
                    break;

                case 5:
                    if (!usuarioLogado.isAdministrador()) {
                        System.out.println("Acesso negado: apenas administradores.");
                        break;
                    }
                    removerProfissional(scanner, repository, consultaRepository);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao != 0);
    }

    // CADASTRAR PROFISSIONAL
    private static void cadastrarProfissional(
            Scanner scanner,
            ProfissionalSaudeRepository repository) {

        System.out.println("\n--- CADASTRAR PROFISSIONAL ---");
        System.out.println("1 - Médico");
        System.out.println("2 - Enfermeiro");
        System.out.print("Escolha o tipo: ");

        int tipo = lerInteiro(scanner);

        if (tipo != 1 && tipo != 2) {
            System.out.println("Tipo inválido!");
            return;
        }

        System.out.print("Nome: ");
        String nome = scanner.nextLine();

        System.out.print("Telefone: ");
        String telefone = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Data de contratação: ");
        String data = scanner.nextLine();

        System.out.print("Registro profissional: ");
        String registro = scanner.nextLine();

        System.out.print("Profissional está ativo? (s/n): ");
        boolean status = scanner.nextLine().equalsIgnoreCase("s");

        ProfissionalSaude profissional;

        if (tipo == 1) {

            System.out.print("Especialidade: ");
            String especialidade = scanner.nextLine();

            profissional = new Medico(
                    nome, telefone, email, status,
                    data, registro, especialidade
            );

        } else {

            System.out.print("Setor: ");
            String setor = scanner.nextLine();

            profissional = new Enfermeiro(
                    nome, telefone, email, status,
                    data, registro, setor
            );
        }

        if (repository.cadastrar(profissional)) {
            System.out.println("Profissional cadastrado com sucesso!");
        } else {
            System.out.println("Já existe um profissional com esse registro!");
        }
    }

    // LISTAR PROFISSIONAIS
    private static void listarProfissionais(
            ProfissionalSaudeRepository repository) {

        System.out.println("\n--- LISTA DE PROFISSIONAIS ---");

        List<ProfissionalSaude> profissionais = repository.listarTodos();

        if (profissionais.isEmpty()) {
            System.out.println("Nenhum profissional cadastrado.");
            return;
        }

        for (ProfissionalSaude p : profissionais) {

            System.out.println("\n--------------------");
            System.out.println("Nome: " + p.getNome());
            System.out.println("Telefone: " + p.getTelefone());
            System.out.println("Email: " + p.getEmail());
            System.out.println("Registro: " + p.getRegistroDoProfissional());
            System.out.println("Data de contratação: " + p.getDataContratacao());
            System.out.println("Status: " + (p.getStatus() ? "Ativo" : "Inativo"));

            if (p instanceof Medico) {

                System.out.println("Tipo: Médico");
                System.out.println("Especialidade: " +
                        ((Medico) p).getEspecialidade());

            } else if (p instanceof Enfermeiro) {

                System.out.println("Tipo: Enfermeiro");
                System.out.println("Setor: " +
                        ((Enfermeiro) p).getSetor());
            }
        }
    }

    // BUSCAR PROFISSIONAL
    private static void buscarProfissional(
            Scanner scanner,
            ProfissionalSaudeRepository repository) {

        System.out.println("\n--- BUSCAR PROFISSIONAL ---");

        System.out.print("Informe o registro profissional: ");
        String registro = scanner.nextLine();

        ProfissionalSaude p = repository.buscarPorRegistro(registro);

        if (p == null) {
            System.out.println("Profissional não encontrado.");
            return;
        }

        System.out.println("\nNome: " + p.getNome());
        System.out.println("Telefone: " + p.getTelefone());
        System.out.println("Email: " + p.getEmail());
        System.out.println("Registro: " + p.getRegistroDoProfissional());
        System.out.println("Data de contratação: " + p.getDataContratacao());
        System.out.println("Status: " + (p.getStatus() ? "Ativo" : "Inativo"));

        if (p instanceof Medico) {

            System.out.println("Tipo: Médico");
            System.out.println("Especialidade: " +
                    ((Medico) p).getEspecialidade());

        } else if (p instanceof Enfermeiro) {

            System.out.println("Tipo: Enfermeiro");
            System.out.println("Setor: " +
                    ((Enfermeiro) p).getSetor());
        }
    }

    // ATUALIZAR PROFISSIONAL
    private static void atualizarProfissional(
            Scanner scanner,
            ProfissionalSaudeRepository repository) {

        System.out.println("\n--- ATUALIZAR PROFISSIONAL ---");

        System.out.print("Registro do profissional: ");
        String registro = scanner.nextLine();

        ProfissionalSaude existente = repository.buscarPorRegistro(registro);

        if (existente == null) {
            System.out.println("Profissional não encontrado.");
            return;
        }

        System.out.print("Novo nome: ");
        String nome = scanner.nextLine();

        System.out.print("Novo telefone: ");
        String telefone = scanner.nextLine();

        System.out.print("Novo email: ");
        String email = scanner.nextLine();

        System.out.print("Está ativo? (s/n): ");
        boolean status = scanner.nextLine().equalsIgnoreCase("s");

        ProfissionalSaude atualizado;

        if (existente instanceof Medico) {

            System.out.print("Nova especialidade: ");
            String especialidade = scanner.nextLine();

            atualizado = new Medico(
                    nome, telefone, email, status,
                    existente.getDataContratacao(),
                    existente.getRegistroDoProfissional(),
                    especialidade
            );

        } else {

            System.out.print("Novo setor: ");
            String setor = scanner.nextLine();

            atualizado = new Enfermeiro(
                    nome, telefone, email, status,
                    existente.getDataContratacao(),
                    existente.getRegistroDoProfissional(),
                    setor
            );
        }

        if (repository.atualizar(registro, atualizado)) {
            System.out.println("Profissional atualizado com sucesso!");
        } else {
            System.out.println("Não foi possível atualizar o profissional.");
        }
    }

    // REMOVER PROFISSIONAL
    private static void removerProfissional(
            Scanner scanner,
            ProfissionalSaudeRepository repository,
            ConsultaRepository consultaRepository) {

        System.out.println("\n--- REMOVER PROFISSIONAL ---");

        System.out.print("Registro do profissional: ");
        String registro = scanner.nextLine();

        // mesma ideia do paciente. se o profissional saiu da clinica
        // da pra so desativar ele no atualizar
        if (consultaRepository.profissionalTemConsultas(registro)) {
            System.out.println("Não é possível remover: o profissional possui consultas.");
            System.out.println("Se ele saiu da clínica, desative-o em Atualizar profissional.");
            return;
        }

        System.out.print("Confirma a remoção? (s/n): ");
        String confirmacao = scanner.nextLine();

        if (confirmacao.equalsIgnoreCase("s")) {

            if (repository.remover(registro)) {
                System.out.println("Profissional removido com sucesso!");
            } else {
                System.out.println("Profissional não encontrado.");
            }

        } else {
            System.out.println("Remoção cancelada.");
        }
    }


    // ==========================================
    // GERENCIAMENTO DE AGENDAS
    // ==========================================

    private static void menuAgendas(
            Scanner scanner,
            ProfissionalSaudeRepository repository,
            AgendaRepository agendaRepository,
            Map<String, Agenda> agendas) {

        int opcao;

        do {
            System.out.println("\n===== GERENCIAR AGENDAS =====");
            System.out.println("1 - Cadastrar horário");
            System.out.println("2 - Listar horários cadastrados");
            System.out.println("3 - Consultar disponibilidade");
            System.out.println("4 - Ocupar horário");
            System.out.println("5 - Liberar horário");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro(scanner);

            switch (opcao) {
                case 1:
                    cadastrarHorarioAgenda(
                        scanner, repository, agendaRepository, agendas
                    );
                    break;

                case 2:
                    listarHorariosAgenda(scanner, repository, agendas);
                    break;

                case 3:
                    consultarDisponibilidadeAgenda(scanner, repository, agendas);
                    break;

                case 4:
                    ocuparHorarioAgenda(
                        scanner, repository, agendaRepository, agendas
                    );
                    break;

                case 5:
                    liberarHorarioAgenda(
                        scanner, repository, agendaRepository, agendas
                    );
                    break;

                case 0:
                    break;

                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao != 0);
    }

    // Localiza o profissional e obtém (ou cria) sua agenda.
    private static Agenda selecionarAgenda(
            Scanner scanner,
            ProfissionalSaudeRepository repository,
            Map<String, Agenda> agendas) {

        System.out.println("\n--- SELECIONAR PROFISSIONAL ---");

        List<ProfissionalSaude> profissionais = repository.listarTodos();

        if (profissionais.isEmpty()) {
            System.out.println("Nenhum profissional cadastrado.");
            return null;
        }

        for (ProfissionalSaude p : profissionais) {
            System.out.println(
                p.getNome() + " | Registro: " +
                p.getRegistroDoProfissional() +
                " | Status: " + (p.getStatus() ? "Ativo" : "Inativo")
            );
        }

        System.out.print("\nInforme o registro profissional: ");
        String registro = scanner.nextLine();

        ProfissionalSaude profissional =
                repository.buscarPorRegistro(registro);

        if (profissional == null) {
            System.out.println("Profissional não encontrado.");
            return null;
        }

        // Cada registro profissional possui sua própria agenda.
        String registroProfissional = profissional.getRegistroDoProfissional();
        return agendas.computeIfAbsent(
            registroProfissional,
            chave -> new Agenda(profissional)
        );
    }

    // Lê uma data no formato ISO: AAAA-MM-DD.
    private static LocalDate lerData(Scanner scanner) {
        System.out.print("Data (AAAA-MM-DD): ");
        return LocalDate.parse(scanner.nextLine());
    }

    // Lê um horário no formato HH:mm.
    private static LocalTime lerHorario(Scanner scanner, String mensagem) {
        System.out.print(mensagem + " (HH:mm): ");
        return LocalTime.parse(scanner.nextLine());
    }

    private static void imprimirTabelaHorarios(
            Agenda agenda,
            List<HoraAtendimento> horarios) {

        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm");

        System.out.println(
            "\n===== HORÁRIOS DE " +
            agenda.getResponsavel().getNome() + " ====="
        );

        for (int i = 0; i < horarios.size(); i++) {
            HoraAtendimento horario = horarios.get(i);
            System.out.printf(
                "%d - %s | %s às %s | %s%n",
                i + 1,
                horario.getData().format(formatoData),
                horario.getHoraInicio().format(formatoHora),
                horario.getHoraFim().format(formatoHora),
                horario.isDisponivel() ? "Disponível" : "Ocupado"
            );
        }
    }

    private static void listarHorariosAgendaProfissional(Agenda agenda) {
        List<HoraAtendimento> horarios = agenda.getHora();

        if (horarios.isEmpty()) {
            System.out.println("Não existem horários cadastrados na sua agenda.");
            return;
        }

        imprimirTabelaHorarios(agenda, horarios);
    }

    private static HoraAtendimento selecionarHorario(
            Scanner scanner,
            Agenda agenda) {

        List<HoraAtendimento> horarios = agenda.getHora();

        if (horarios.isEmpty()) {
            System.out.println("Nenhum horário cadastrado para este profissional.");
            return null;
        }

        imprimirTabelaHorarios(agenda, horarios);
        System.out.print("Escolha um horário (0 para cancelar): ");
        int opcao = lerInteiro(scanner);

        if (opcao == 0) {
            return null;
        }

        if (opcao < 1 || opcao > horarios.size()) {
            System.out.println("Opção de horário inválida.");
            return null;
        }

        return horarios.get(opcao - 1);
    }

    // CADASTRAR HORÁRIO NA AGENDA
    private static void cadastrarHorarioAgenda(
            Scanner scanner,
            ProfissionalSaudeRepository repository,
            AgendaRepository agendaRepository,
            Map<String, Agenda> agendas) {

        Agenda agenda = selecionarAgenda(scanner, repository, agendas);

        if (agenda == null) {
            return;
        }

        try {
            LocalDate data = lerData(scanner);
            LocalTime inicio = lerHorario(scanner, "Horário de início");
            LocalTime fim = lerHorario(scanner, "Horário de fim");
            if (data.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                    "Não é possível cadastrar um horário em uma data passada.");}

            if (data.equals(LocalDate.now()) &&
                !inicio.isAfter(LocalTime.now())) {

                throw new IllegalArgumentException(
                    "Não é possível cadastrar um horário que já passou."
                );
            }

            HoraAtendimento novoHorario =
                    new HoraAtendimento(data, inicio, fim);

            if (agenda.adicionarHorario(novoHorario)) {
                if (salvarAgendas(agendaRepository, agendas)) {
                    System.out.println("Horário cadastrado com sucesso!");
                } else {
                    System.out.println(
                        "O horário foi cadastrado apenas nesta sessão; não foi salvo no arquivo."
                    );
                }
            } else {
                System.out.println(
                    "Não foi possível cadastrar: existe conflito com outro horário."
                );
            }

        } catch (DateTimeParseException e) {
            System.out.println(
                "Data ou horário inválido. Use AAAA-MM-DD e HH:mm."
            );
        } catch (IllegalArgumentException e) {
            System.out.println("Não foi possível cadastrar: " + e.getMessage());
        }
    }

    // LISTAR HORÁRIOS CADASTRADOS
    private static void listarHorariosAgenda(
            Scanner scanner,
            ProfissionalSaudeRepository repository,
            Map<String, Agenda> agendas) {

        Agenda agenda = selecionarAgenda(scanner, repository, agendas);

        if (agenda == null) {
            return;
        }

        List<HoraAtendimento> horarios = agenda.getHora();

        if (horarios.isEmpty()) {
            System.out.println("Nenhum horário cadastrado para este profissional.");
            return;
        }

        imprimirTabelaHorarios(agenda, horarios);
    }

    // CONSULTAR DISPONIBILIDADE
    private static void consultarDisponibilidadeAgenda(
            Scanner scanner,
            ProfissionalSaudeRepository repository,
            Map<String, Agenda> agendas) {

        Agenda agenda = selecionarAgenda(scanner, repository, agendas);

        if (agenda == null) {
            return;
        }

        HoraAtendimento horario = selecionarHorario(scanner, agenda);

        if (horario == null) {
            return;
        }

        if (agenda.verificarDisponibilidade(
                horario.getData(),
                horario.getHoraInicio(),
                horario.getHoraFim())) {
            System.out.println("O horário está disponível!");
        } else {
            System.out.println("O horário não está disponível.");
        }
    }

    // OCUPAR HORÁRIO
    private static void ocuparHorarioAgenda(
            Scanner scanner,
            ProfissionalSaudeRepository repository,
            AgendaRepository agendaRepository,
            Map<String, Agenda> agendas) {

        Agenda agenda = selecionarAgenda(scanner, repository, agendas);

        if (agenda == null) {
            return;
        }

        HoraAtendimento horario = selecionarHorario(scanner, agenda);

        if (horario == null) {
            return;
        }

        if (agenda.ocuparHorario(
                horario.getData(),
                horario.getHoraInicio(),
                horario.getHoraFim())) {
            if (salvarAgendas(agendaRepository, agendas)) {
                System.out.println("Horário ocupado com sucesso!");
            } else {
                System.out.println(
                    "O horário foi ocupado apenas nesta sessão; a alteração não foi salva no arquivo."
                );
            }
        } else {
            System.out.println(
                "Não foi possível ocupar. Verifique a disponibilidade e o status do profissional."
            );
        }
    }

    // LIBERAR HORÁRIO
    private static void liberarHorarioAgenda(
            Scanner scanner,
            ProfissionalSaudeRepository repository,
            AgendaRepository agendaRepository,
            Map<String, Agenda> agendas) {

        Agenda agenda = selecionarAgenda(scanner, repository, agendas);

        if (agenda == null) {
            return;
        }

        HoraAtendimento horario = selecionarHorario(scanner, agenda);

        if (horario == null) {
            return;
        }

        if (agenda.liberarHorario(
                horario.getData(),
                horario.getHoraInicio(),
                horario.getHoraFim())) {
            if (salvarAgendas(agendaRepository, agendas)) {
                System.out.println("Horário liberado com sucesso!");
            } else {
                System.out.println(
                    "O horário foi liberado apenas nesta sessão; a alteração não foi salva no arquivo."
                );
            }
        } else {
            System.out.println(
                "Não foi possível liberar. Verifique se o horário existe e está ocupado."
            );
        }
    }

    private static boolean salvarAgendas(
            AgendaRepository agendaRepository,
            Map<String, Agenda> agendas) {

        try {
            agendaRepository.salvar(agendas);
            return true;
        } catch (IOException e) {
            System.out.println("Erro ao salvar as agendas: " + e.getMessage());
            return false;
        }
    }
    private static void menuConsultas(
        Scanner scanner,
        PacienteRepository pacienteRepository,
        ProfissionalSaudeRepository profissionalRepository,
        AgendaRepository agendaRepository,
        ConsultaRepository consultaRepository,
        Map<String, Agenda> agendas) {

    int opcao;

    do {
        System.out.println("\n===== GERENCIAR CONSULTAS =====");
        System.out.println("1 - Agendar consulta");
        System.out.println("2 - Listar consultas");
        System.out.println("3 - Buscar consulta");
        System.out.println("4 - Cancelar consulta");
        System.out.println("5 - Atualizar status");
        System.out.println("6 - Remover consulta cancelada");
        System.out.println("0 - Voltar");

        System.out.print("Escolha uma opção: ");

        opcao = lerInteiro(scanner);

        switch (opcao) {
            case 1:
                agendarConsulta(
                    scanner,
                    pacienteRepository,
                    profissionalRepository,
                    consultaRepository,
                    agendas
                );
                break;
            case 2:
                listarConsultas(consultaRepository);
                break;
            case 3:
                buscarConsulta(scanner, consultaRepository);
                break;
            case 4:
                cancelarConsulta(scanner, consultaRepository);
                break;
            case 5:
                atualizarStatusConsulta(scanner, consultaRepository);
                break;
            case 6:
                removerConsulta(scanner, consultaRepository);
                break;
            case 0:
                System.out.println("Voltando...");
                break;
            default:
                System.out.println("Opção inválida.");
        }

    } while (opcao != 0);
}

    private static void agendarConsulta(
            Scanner scanner,
            PacienteRepository pacienteRepository,
            ProfissionalSaudeRepository profissionalRepository,
            ConsultaRepository consultaRepository,
            Map<String, Agenda> agendas) {

        List<Paciente> pacientes = pacienteRepository.listarTodos();
        if (pacientes.isEmpty()) {
            System.out.println("Nenhum paciente cadastrado.");
            return;
        }

        System.out.println("\n--- PACIENTES ---");
        for (Paciente paciente : pacientes) {
            System.out.println(
                "Prontuário: " + paciente.getProntuario() +
                " | Nome: " + paciente.getNome()
            );
        }

        System.out.print("Informe o prontuário do paciente: ");
        Paciente paciente =
                pacienteRepository.buscarPorProntuario(scanner.nextLine());

        if (paciente == null) {
            System.out.println("Paciente não encontrado.");
            return;
        }

        Agenda agenda =
                selecionarAgenda(scanner, profissionalRepository, agendas);
        if (agenda == null) {
            return;
        }

        List<HoraAtendimento> disponiveis =
                agenda.listarHorariosDisponiveis();
        if (disponiveis.isEmpty()) {
            System.out.println("Nenhum horário disponível.");
            return;
        }

        imprimirTabelaHorarios(agenda, disponiveis);
        System.out.print("Escolha um horário disponível (0 para cancelar): ");
        int opcaoHorario = lerInteiro(scanner);

        if (opcaoHorario == 0) {
            return;
        }
        if (opcaoHorario < 1 || opcaoHorario > disponiveis.size()) {
            System.out.println("Opção de horário inválida.");
            return;
        }

        HoraAtendimento horario = disponiveis.get(opcaoHorario - 1);

        System.out.println("Tipo de atendimento:");
        System.out.println("1 - PARTICULAR");
        System.out.println("2 - CONVENIO");
        System.out.print("Escolha uma opção: ");
        int tipoOpcao = lerInteiro(scanner);

        TipoAtendimento tipo;
        if (tipoOpcao == 1) {
            tipo = TipoAtendimento.PARTICULAR;
        } else if (tipoOpcao == 2) {
            tipo = TipoAtendimento.CONVENIO;
        } else {
            System.out.println("Tipo de atendimento inválido.");
            return;
        }

        try {
            Consulta consulta = new Consulta(
                paciente,
                agenda.getResponsavel(),
                horario,
                tipo
            );
           try {
            if (consultaRepository.cadastrar(consulta)) {       
                System.out.println("Consulta agendada com sucesso!");      
                System.out.println("ID: " + consulta.getId());
    
            } else {      
                System.out.println(            
                    "Não foi possível agendar. Verifique os dados e a disponibilidade."     
                );  
            }
} catch (AtendimentoInvalidoException e) {
    System.out.println(e.getMessage());
} catch(ConflitoHorarioException e){
    System.out.println(e.getMessage());
}
   
        } catch (IOException e) {
            System.out.println("Erro ao salvar a consulta: " + e.getMessage());
        } catch (RegraNegocioException e) {
            System.out.println("Agendamento não permitido: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Dados da consulta inválidos: " + e.getMessage());
        }

    }

    private static void listarConsultas(
            ConsultaRepository consultaRepository) {

        List<Consulta> consultas = consultaRepository.listarTodas();
        if (consultas.isEmpty()) {
            System.out.println("Nenhuma consulta cadastrada.");
            return;
        }

        System.out.println("\n===== LISTA DE CONSULTAS =====");
        for (Consulta consulta : consultas) {
            imprimirConsulta(consulta);
        }
    }

    private static void buscarConsulta(
            Scanner scanner,
            ConsultaRepository consultaRepository) {

        System.out.print("Informe o ID da consulta: ");
        String id = scanner.nextLine();
        Consulta consulta = consultaRepository.buscarPorId(id);

        if (consulta == null) {
            System.out.println("Consulta não encontrada.");
            return;
        }

        imprimirConsulta(consulta);
    }

    private static void cancelarConsulta(
            Scanner scanner,
            ConsultaRepository consultaRepository) {

        System.out.print("Informe o ID da consulta: ");
        String id = scanner.nextLine();

        try {
            if (consultaRepository.cancelar(id)) {
                System.out.println("Consulta cancelada com sucesso!");
            } else {
                System.out.println(
                    "Não foi possível cancelar. Verifique se a consulta existe e está agendada."
                );
            }
        } catch (IOException e) {
            System.out.println("Erro ao cancelar a consulta: " + e.getMessage());
        }
    }

    private static void atualizarStatusConsulta(
            Scanner scanner,
            ConsultaRepository consultaRepository) {

        System.out.print("Informe o ID da consulta: ");
        String id = scanner.nextLine();

        Consulta consulta = consultaRepository.buscarPorId(id);

        if (consulta == null) {
            System.out.println("Consulta não encontrada.");
            return;}

        if (consulta.getStatus() != StatusConsultas.AGENDADA) {
            System.out.println(
                "Apenas consultas agendadas podem ter o status atualizado.");
            return;}

        System.out.println("1 - REALIZADA");
        System.out.println("2 - CANCELADA");
        System.out.print("Escolha o novo status: ");

        int opcaoStatus = lerInteiro(scanner);

        try {
            boolean sucesso;

            if (opcaoStatus == 1) {
                sucesso = consultaRepository.realizar(id);
            } else if (opcaoStatus == 2) {
                sucesso = consultaRepository.cancelar(id);
            } else {
                System.out.println("Status inválido.");
                return;}
            
            if (sucesso) {
                System.out.println(
                    "Status atualizado com sucesso!");
            } else {
                System.out.println(
                    "Não foi possível atualizar o status.");}

        } catch (RegraNegocioException e) {
            System.out.println(e.getMessage());

        } catch (IOException e) {
            System.out.println(
                "Erro ao atualizar a consulta: " + e.getMessage());}
    }

    private static void menuConsultasProfissional(
        Scanner scanner,
        ConsultaRepository consultaRepository,
        ProfissionalSaude profissionalLogado) {

    int opcao;

    do {
        System.out.println("\n===== MINHAS CONSULTAS =====");
        System.out.println("1 - Listar minhas consultas");
        System.out.println("2 - Marcar consulta como realizada");
        System.out.println("0 - Voltar");
        System.out.print("Escolha uma opção: ");

        opcao = lerInteiro(scanner);

        switch (opcao) {
            case 1: {
                List<Consulta> consultas =
                        consultaRepository.listarPorProfissional(
                                profissionalLogado.getRegistroDoProfissional());

                if (consultas.isEmpty()) {
                    System.out.println("Você não possui consultas cadastradas.");
                } else {
                    for (Consulta consulta : consultas) {
                        imprimirConsulta(consulta);
                    }
                }
                break;
            }

            case 2: {
                List<Consulta> consultas =
                        consultaRepository.listarPorProfissional(
                                profissionalLogado.getRegistroDoProfissional());

                if (consultas.isEmpty()) {
                    System.out.println("Você não possui consultas cadastradas.");
                    break;
                }

                System.out.println("\n--- SUAS CONSULTAS ---");
                for (Consulta consulta : consultas) {
                    imprimirConsulta(consulta);
                }

                System.out.print("\nInforme o ID da consulta: ");
                String id = scanner.nextLine();

                try {
                    boolean sucesso = consultaRepository.realizar(
                            id,
                            profissionalLogado.getRegistroDoProfissional());

                    if (sucesso) {
                        System.out.println("Consulta marcada como realizada!");
                    } else {
                        System.out.println(
                                "Não foi possível realizar a consulta. "
                                + "Verifique o ID, o profissional e o status.");
                    }

                } catch (RegraNegocioException e) {
                    System.out.println(e.getMessage());
                } catch (IOException e) {
                    System.out.println(
                            "Erro ao atualizar a consulta: " + e.getMessage());
                }
                break;
            }
            

            case 0:
                break;

            default:
                System.out.println("Opção inválida!");
        }

    } while (opcao != 0);
}
    
    // remover consulta (so as canceladas, a regra ta no repository)
    private static void removerConsulta(
            Scanner scanner,
            ConsultaRepository consultaRepository) {

        System.out.print("Informe o ID da consulta: ");
        String id = scanner.nextLine();

        try {
            if (consultaRepository.remover(id)) {
                System.out.println("Consulta removida com sucesso!");
            } else {
                System.out.println("Consulta não encontrada.");
            }
        } catch (RegraNegocioException e) {
            System.out.println(e.getMessage());
        } catch (IOException e) {
            System.out.println("Erro ao remover a consulta: " + e.getMessage());
        }
    }

    private static void imprimirConsulta(Consulta consulta) {
        DateTimeFormatter formatoData =
                DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter formatoHora =
                DateTimeFormatter.ofPattern("HH:mm");

        System.out.println(
            "ID: " + consulta.getId() +
            " | Paciente: " + consulta.getPaciente().getNome() +
            " (" + consulta.getPaciente().getProntuario() + ")" +
            " | Profissional: " + consulta.getProfissional().getNome() +
            " | Data: " + consulta.getHorario().getData().format(formatoData) +
            " | Hora: " +
                consulta.getHorario().getHoraInicio().format(formatoHora) +
                " às " +
                consulta.getHorario().getHoraFim().format(formatoHora) +
            " | Tipo: " + consulta.getTipo() +
            " | Status: " + consulta.getStatus()
        );
    }

    private static ProfissionalSaude buscarProfissionalLogado(
            Usuario usuario,
            ProfissionalSaudeRepository repository) {

        if (!usuario.isProfissional()) {
            return null;
        }

        ProfissionalSaude profissional = repository.buscarPorRegistro(
                usuario.getRegistroProfissional());

        if (profissional == null || !profissional.getStatus()) {
            System.out.println(
                    "Profissional vinculado não encontrado ou inativo.");
            return null;
        }

        return profissional;
    }

}
