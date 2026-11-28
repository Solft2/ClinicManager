package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Agenda;
import model.HoraAtendimento;
import model.ProfissionalSaude;

public class AgendaRepository {

    private final Path arquivo = Paths.get("dados", "agenda.txt");
    private final List<String> registrosSemProfissional = new ArrayList<>();

    public Map<String, Agenda> carregar(
            ProfissionalSaudeRepository profissionalRepository)
            throws IOException {

        Map<String, Agenda> agendas = new HashMap<>();
        registrosSemProfissional.clear();

        if (!Files.exists(arquivo)) {
            return agendas;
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
                if (campos.length != 5) {
                    throw new IOException(
                        "Registro inválido em dados/agenda.txt, linha " +
                        numeroLinha + "."
                    );
                }

                String registro = campos[0];
                LocalDate data;
                LocalTime inicio;
                LocalTime fim;
                boolean disponivel;

                try {
                    data = LocalDate.parse(campos[1]);
                    inicio = LocalTime.parse(campos[2]);
                    fim = LocalTime.parse(campos[3]);
                } catch (DateTimeParseException e) {
                    throw new IOException(
                        "Data ou horário inválido em dados/agenda.txt, linha " +
                        numeroLinha + ".",
                        e
                    );
                }

                if ("true".equalsIgnoreCase(campos[4])) {
                    disponivel = true;
                } else if ("false".equalsIgnoreCase(campos[4])) {
                    disponivel = false;
                } else {
                    throw new IOException(
                        "Situação inválida em dados/agenda.txt, linha " +
                        numeroLinha + ". Use true ou false."
                    );
                }

                ProfissionalSaude profissional =
                        profissionalRepository.buscarPorRegistro(registro);

                if (profissional == null) {
                    registrosSemProfissional.add(linha);
                    continue;
                }

                HoraAtendimento horario;
                try {
                    horario = new HoraAtendimento(data, inicio, fim);
                } catch (IllegalArgumentException e) {
                    throw new IOException(
                        "Horário inválido em dados/agenda.txt, linha " +
                        numeroLinha + ": " + e.getMessage(),
                        e
                    );
                }

                if (!disponivel) {
                    horario.ocuparHorario();
                }

                String registroProfissional =
                        profissional.getRegistroDoProfissional();
                Agenda agenda = agendas.get(registroProfissional);

                if (agenda == null) {
                    agenda = new Agenda(profissional);
                    agendas.put(registroProfissional, agenda);
                }

                if (!agenda.adicionarHorario(horario)) {
                    throw new IOException(
                        "Horários conflitantes para o registro " +
                        registroProfissional + " em dados/agenda.txt, linha " +
                        numeroLinha + "."
                    );
                }
            }
        }

        return agendas;
    }

    public void salvar(Map<String, Agenda> agendas) throws IOException {
        Path diretorio = arquivo.getParent();
        Files.createDirectories(diretorio);

        Path arquivoTemporario =
                Files.createTempFile(diretorio, "agenda-", ".tmp");

        try {
            try (BufferedWriter escritor =
                    Files.newBufferedWriter(
                        arquivoTemporario,
                        StandardCharsets.UTF_8)) {

                for (Agenda agenda : agendas.values()) {
                    String registro = agenda.getResponsavel()
                            .getRegistroDoProfissional();

                    for (HoraAtendimento horario : agenda.getHora()) {
                        escritor.write(
                            registro + ";" +
                            horario.getData() + ";" +
                            horario.getHoraInicio() + ";" +
                            horario.getHoraFim() + ";" +
                            horario.isDisponivel()
                        );
                        escritor.newLine();
                    }
                }

                for (String registro : registrosSemProfissional) {
                    escritor.write(registro);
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
}
