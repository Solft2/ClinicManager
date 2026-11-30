package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import enums.StatusConsultas;
import exceptions.AtendimentoInvalidoException;
import exceptions.ConflitoHorarioException;
import exceptions.RegraNegocioException;
import model.Agenda;
import model.Consulta;
import model.HoraAtendimento;
import model.ModalidadeAtendimento;
import model.Paciente;
import model.ProfissionalSaude;
import model.TipoAtendimento;

public class ConsultaRepository {

    private final Path arquivo = Path.of("dados", "consultas.txt");
    private final List<Consulta> consultas = new ArrayList<>();
    private final PacienteRepository pacienteRepository;
    private final ProfissionalSaudeRepository profissionalRepository;
    private final AgendaRepository agendaRepository;
    private final Map<String, Agenda> agendas;

    public ConsultaRepository(
            PacienteRepository pacienteRepository,
            ProfissionalSaudeRepository profissionalRepository,
            AgendaRepository agendaRepository,
            Map<String, Agenda> agendas) throws IOException {

        if (pacienteRepository == null || profissionalRepository == null ||
            agendaRepository == null || agendas == null) {
            throw new IllegalArgumentException(
                "Os repositórios e as agendas são obrigatórios."
            );
        }

        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
        this.agendaRepository = agendaRepository;
        this.agendas = agendas;
        carregarArquivo();
    }

    public boolean salvar(Consulta consulta) throws IOException {
        if (consulta == null) {
            throw new IllegalArgumentException(
                "A consulta informada não pode ser nula."
            );
        }

        if (buscarPorId(consulta.getId()) != null ||
            !referenciasValidas(consulta)) {
            return false;
        }

        if (consultaAgendadaNoMesmoHorario(consulta, null)) {
            throw new ConflitoHorarioException(
                "O paciente ou o profissional já possui uma consulta " +
                "agendada nesse horário."
            );
        }

        Agenda agenda = localizarAgenda(consulta.getProfissional());
        HoraAtendimento horario = localizarHorario(agenda, consulta);

        if (consulta.getStatus() != StatusConsultas.AGENDADA) {
            throw new RegraNegocioException(
                "Uma nova consulta deve iniciar como AGENDADA, o status da consulta está incorreto");}

        ModalidadeAtendimento modalidade =
                ModalidadeAtendimento.criar(consulta.getTipo());

        modalidade.validar(
            consulta.getPaciente(),
            agenda.getResponsavel(),
            horario.getData());
        
            long duracao = horario.calcularDuracao();

        
            if (!agenda.getResponsavel().validarAtendimento(duracao)) {
                throw new AtendimentoInvalidoException(
                    "Atendimento inválido: Verifique se o profissional está ativo e se a duração do horário é permitida."
                );
         }
        if (!horario.isDisponivel()) {
            throw new RegraNegocioException(
                "O horário escolhido não está disponível");}

        if (!java.time.LocalDateTime.of(
                horario.getData(),
                horario.getHoraInicio()
            ).isAfter(java.time.LocalDateTime.now())) {

            throw new RegraNegocioException(
                "Não é possível agendar em um horário passado, marque em um horário futuro");}

        boolean reservouHorario = true;

        if (reservouHorario &&
            !agenda.ocuparHorario(
                horario.getData(),
                horario.getHoraInicio(),
                horario.getHoraFim())) {
            return false;
        }

        consultas.add(consulta);
        try {
            if (reservouHorario) {
                agendaRepository.salvar(agendas);
            }
            salvarArquivo();
        } catch (IOException e) {
            consultas.remove(consulta);
            if (reservouHorario) {
                horario.liberarHorario();
                try {
                    agendaRepository.salvar(agendas);
                } catch (IOException erroRestauracao) {
                    e.addSuppressed(erroRestauracao);
                }
            }
            throw e;
        }

        return true;
    }

    public boolean cadastrar(Consulta consulta) throws IOException {
        return salvar(consulta);
    }

    public List<Consulta> listarTodas() {
        return new ArrayList<>(consultas);
    }

    public Consulta buscarPorId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }

        for (Consulta consulta : consultas) {
            if (consulta.getId().equals(id)) {
                return consulta;
            }
        }

        return null;
    }

    public boolean atualizar(String id, Consulta novosDados)
            throws IOException {

        Consulta existente = buscarPorId(id);
        if (existente == null || novosDados == null ||
            !existente.getId().equals(novosDados.getId()) ||
            !mesmaReserva(existente, novosDados) ||
            !referenciasValidas(novosDados)) {
            return false;
        }

        if (consultaAgendadaNoMesmoHorario(
                novosDados,
                existente.getId()
            )) {
            throw new ConflitoHorarioException(
                "O paciente ou o profissional já possui uma consulta " +
                "agendada nesse horário."
            );
        }

        StatusConsultas statusAtual = existente.getStatus();
        StatusConsultas novoStatus = novosDados.getStatus();

        if (statusAtual == StatusConsultas.AGENDADA &&
            novoStatus == StatusConsultas.CANCELADA) {
            return cancelar(id);
        }

        if (statusAtual != StatusConsultas.AGENDADA &&
            statusAtual != novoStatus) {
            return false;
        }

        int indice = consultas.indexOf(existente);
        consultas.set(indice, novosDados);

        try {
            salvarArquivo();
        } catch (IOException e) {
            consultas.set(indice, existente);
            throw e;
        }

        return true;
    }

 public boolean cancelar(String id) throws IOException {

    Consulta consulta = buscarPorId(id);

    if (consulta == null ||
        consulta.getStatus() != StatusConsultas.AGENDADA) {
        return false;
    }

    Agenda agenda = localizarAgenda(consulta.getProfissional());

    if (agenda == null) {
        return false;
    }

    HoraAtendimento horario = localizarHorario(agenda, consulta);

    if (horario == null ||
        !agenda.liberarHorario(
            horario.getData(),
            horario.getHoraInicio(),
            horario.getHoraFim())) {
        return false;
    }

    if (!consulta.cancelar()) {
        horario.ocuparHorario();
        return false;
    }

    try {

        agendaRepository.salvar(agendas);
        salvarArquivo();

    } catch (IOException e) {

        consulta.restaurarAgendada();

        if (!horario.ocuparHorario()) {
            e.addSuppressed(new IOException(
                "Não foi possível restaurar o horário reservado."
            ));
        }

        try {
            agendaRepository.salvar(agendas);
            salvarArquivo();

        } catch (IOException erroRestauracao) {
            e.addSuppressed(erroRestauracao);
        }

        throw e;
    }

    return true;
}



    // so deixo remover consulta cancelada, fiz assim pq se ela tiver agendada
    // o horario ia continuar ocupado na agenda, e se ja foi realizada ela faz
    // parte do historico do paciente entao nao pode sumir
    public boolean remover(String id) throws IOException {

        Consulta consulta = buscarPorId(id);

        if (consulta == null) {
            return false;
        }

        if (consulta.getStatus() != StatusConsultas.CANCELADA) {
            throw new RegraNegocioException(
                "Só é possível remover consultas canceladas. Status atual: "
                + consulta.getStatus()
            );
        }

        consultas.remove(consulta);
        salvarArquivo();
        return true;
    }

    // ve se o paciente tem alguma consulta (qualquer status)
    public boolean pacienteTemConsultas(String prontuario) {

        for (Consulta consulta : consultas) {
            if (consulta.getPaciente().getProntuario().equals(prontuario)) {
                return true;
            }
        }

        return false;
    }

    // mesma coisa so que pro profissional
    public boolean profissionalTemConsultas(String registro) {

        for (Consulta consulta : consultas) {
            if (consulta.getProfissional().getRegistroDoProfissional()
                    .equalsIgnoreCase(registro)) {
                return true;
            }
        }

        return false;
    }

    private void carregarArquivo() throws IOException {
        if (!Files.exists(arquivo)) {
            return;
        }

        try (BufferedReader leitor =
                Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {

            String linha;
            int numeroLinha = 0;

            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;

                if (linha.trim().isEmpty()) {
                    continue;
                }

                String[] campos = linha.split(";", -1);
                if (campos.length != 8) {
                    throw new IOException(
                        "Registro inválido em dados/consultas.txt, linha " +
                        numeroLinha + "."
                    );
                }

                carregarConsulta(campos, numeroLinha);
            }
        }
    }

    private void carregarConsulta(String[] campos, int numeroLinha)
            throws IOException {

        LocalDate data;
        LocalTime inicio;
        LocalTime fim;
        TipoAtendimento tipo;
        StatusConsultas status;

        try {
            data = LocalDate.parse(campos[3]);
            inicio = LocalTime.parse(campos[4]);
            fim = LocalTime.parse(campos[5]);
            tipo = TipoAtendimento.valueOf(campos[6]);
            status = StatusConsultas.valueOf(campos[7]);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new IOException(
                "Data, horário, tipo ou status inválido em " +
                "dados/consultas.txt, linha " + numeroLinha + ".",
                e
            );
        }

        if (buscarPorId(campos[0]) != null) {
            throw new IOException(
                "ID de consulta duplicado em dados/consultas.txt, linha " +
                numeroLinha + "."
            );
        }

        Paciente paciente =
                pacienteRepository.buscarPorProntuario(campos[1]);
        ProfissionalSaude profissional =
                profissionalRepository.buscarPorRegistro(campos[2]);

        if (paciente == null || profissional == null) {
            throw new IOException(
                "Paciente ou profissional não encontrado para a consulta " +
                campos[0] + " em dados/consultas.txt, linha " + numeroLinha +
                "."
            );
        }

        Agenda agenda = localizarAgenda(profissional);
        HoraAtendimento horario = agenda == null
                ? null
                : localizarHorario(agenda, data, inicio, fim);

        if (horario == null) {
            throw new IOException(
                "Horário da consulta " + campos[0] +
                " não encontrado na agenda, linha " + numeroLinha + "."
            );
        }

        if (status == StatusConsultas.AGENDADA && horario.isDisponivel()) {
            throw new IOException(
                "A consulta AGENDADA " + campos[0] +
                " não ocupa seu horário na agenda."
            );
        }

        Consulta consulta;
        try {
            consulta = new Consulta(
                campos[0],
                paciente,
                profissional,
                horario,
                tipo,
                status
            );
        } catch (IllegalArgumentException e) {
            throw new IOException(
                "Consulta inválida em dados/consultas.txt, linha " +
                numeroLinha + ": " + e.getMessage(),
                e
            );
        }

        if (consultaAgendadaNoMesmoHorario(consulta, null)) {
            throw new IOException(
                "Há mais de uma consulta AGENDADA para o mesmo horário " +
                "em dados/consultas.txt, linha " + numeroLinha + "."
            );
        }

        consultas.add(consulta);
    }

    private void salvarArquivo() throws IOException {
        Path diretorio = arquivo.getParent();
        Files.createDirectories(diretorio);

        Path arquivoTemporario =
                Files.createTempFile(diretorio, "consultas-", ".tmp");

        try {
            try (BufferedWriter escritor =
                    Files.newBufferedWriter(
                        arquivoTemporario,
                        StandardCharsets.UTF_8)) {

                for (Consulta consulta : consultas) {
                    escritor.write(
                        consulta.getId() + ";" +
                        consulta.getPaciente().getProntuario() + ";" +
                        consulta.getProfissional()
                                .getRegistroDoProfissional() + ";" +
                        consulta.getHorario().getData() + ";" +
                        consulta.getHorario().getHoraInicio() + ";" +
                        consulta.getHorario().getHoraFim() + ";" +
                        consulta.getTipo().name() + ";" +
                        consulta.getStatus().name()
                    );
                    escritor.newLine();
                }
            }

            try {
                Files.move(
                    arquivoTemporario,
                    arquivo,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                    arquivoTemporario,
                    arquivo,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }
        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private boolean referenciasValidas(Consulta consulta) {
        Agenda agenda = localizarAgenda(consulta.getProfissional());
        HoraAtendimento horario = localizarHorario(agenda, consulta);

        return pacienteRepository.buscarPorProntuario(
                    consulta.getPaciente().getProntuario()) != null &&
               profissionalRepository.buscarPorRegistro(
                    consulta.getProfissional()
                            .getRegistroDoProfissional()) != null &&
               horario != null;
    }

    private boolean consultaAgendadaNoMesmoHorario(
            Consulta consulta,
            String idIgnorado) {

        if (consulta.getStatus() != StatusConsultas.AGENDADA) {
            return false;
        }

        for (Consulta existente : consultas) {

            if (existente.getStatus() != StatusConsultas.AGENDADA ||
                existente.getId().equals(idIgnorado)) {
                continue;
            }

            boolean mesmoPaciente =
                    existente.getPaciente().getProntuario()
                        .equals(consulta.getPaciente().getProntuario());

            boolean mesmoProfissional =
                    existente.getProfissional()
                        .getRegistroDoProfissional()
                        .equalsIgnoreCase(
                            consulta.getProfissional()
                                .getRegistroDoProfissional());

            boolean conflito =
                    existente.getHorario().verificarConflito(
                        consulta.getHorario());

            if (conflito && (mesmoPaciente || mesmoProfissional)) {
                return true;
            }
        }

        return false;
    }

    private boolean mesmaReserva(Consulta primeira, Consulta segunda) {
        return primeira.getProfissional().getRegistroDoProfissional()
                    .equalsIgnoreCase(
                        segunda.getProfissional()
                                .getRegistroDoProfissional()
                    ) &&
               primeira.getHorario().getData()
                    .equals(segunda.getHorario().getData()) &&
               primeira.getHorario().getHoraInicio()
                    .equals(segunda.getHorario().getHoraInicio()) &&
               primeira.getHorario().getHoraFim()
                    .equals(segunda.getHorario().getHoraFim());
    }

    private Agenda localizarAgenda(ProfissionalSaude profissional) {
        return agendas.get(profissional.getRegistroDoProfissional());
    }

    private HoraAtendimento localizarHorario(
            Agenda agenda,
            Consulta consulta) {

        if (agenda == null) {
            return null;
        }

        return localizarHorario(
            agenda,
            consulta.getHorario().getData(),
            consulta.getHorario().getHoraInicio(),
            consulta.getHorario().getHoraFim()
        );
    }

    private HoraAtendimento localizarHorario(
            Agenda agenda,
            LocalDate data,
            LocalTime inicio,
            LocalTime fim) {

        if (agenda == null) {
            return null;
        }

        for (HoraAtendimento horario : agenda.getHora()) {
            if (horario.getData().equals(data) &&
                horario.getHoraInicio().equals(inicio) &&
                horario.getHoraFim().equals(fim)) {
                return horario;
            }
        }

        return null;
    }
}
