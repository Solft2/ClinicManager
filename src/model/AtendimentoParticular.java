package model;
import java.time.LocalDate;

public class AtendimentoParticular extends ModalidadeAtendimento {

    @Override
    public void validar(
            Paciente paciente,
            ProfissionalSaude profissional,
            LocalDate data) {

        validarDados(paciente, profissional, data);}
      //Deixei pra quem tiver plano tb poder usar particular se quiser, já que em tese na vida real tb pode, se algm quiser mudar a regra de negócio dps só falar
}
