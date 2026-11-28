package model;

import exceptions.PlanoInvalidoException;

public class CoberturaPlano {

    private PlanoSaude planoSaude;
    private TipoAtendimento tipoAtendimento;
    private String especialidade;
    private String procedimento;
    private boolean ativo;

    public CoberturaPlano(PlanoSaude planoSaude,
                          TipoAtendimento tipoAtendimento,
                          String especialidade,
                          String procedimento) {

        if (planoSaude == null) {
            throw new PlanoInvalidoException(
                "A cobertura precisa estar vinculada a um plano");}

        if (tipoAtendimento != TipoAtendimento.CONVENIO) {
            throw new PlanoInvalidoException(
                "A cobertura de plano deve ser do tipo convênio");}

        if (especialidade == null || especialidade.trim().isEmpty()) {
            throw new PlanoInvalidoException(
                "Especificar a especialidade é obrigatório");}

        if (procedimento == null || procedimento.trim().isEmpty()) {
            throw new PlanoInvalidoException(
                "Especificar o procedimento é obrigatório");}

        this.planoSaude = planoSaude;
        this.tipoAtendimento = tipoAtendimento;
        this.especialidade = especialidade;
        this.procedimento = procedimento;
        this.ativo = true;

        planoSaude.adicionarCobertura(this);}

    public PlanoSaude getPlanoSaude() {
        return planoSaude;}

    public TipoAtendimento getTipoAtendimento() {
        return tipoAtendimento;}

    public String getEspecialidade() {
        return especialidade;}

    public String getProcedimento() {
        return procedimento;}

    public boolean isAtivo() {
        return ativo;}

    public boolean verificarCobertura(
            TipoAtendimento tipo,
            String especialidade,
            String procedimento) {

        if (!ativo || !planoSaude.verificarValidade()) {
            return false;}

        if (tipo != this.tipoAtendimento) {
            return false;}

        return this.especialidade.equalsIgnoreCase(especialidade) &&
               this.procedimento.equalsIgnoreCase(procedimento);}

    public void atualizarCobertura(
            String novaEspecialidade,
            String novoProcedimento) {

        if (novaEspecialidade == null ||
            novaEspecialidade.trim().isEmpty() ||
            novoProcedimento == null ||
            novoProcedimento.trim().isEmpty()) {

            throw new PlanoInvalidoException(
                "Especialidade e procedimento são obrigatórios, portanto devem ser definidos");}

        this.especialidade = novaEspecialidade;
        this.procedimento = novoProcedimento;}

    public void desativarCobertura() {
        this.ativo = false;}

    public void ativarCobertura() {
        if (!planoSaude.verificarValidade()) {
            throw new PlanoInvalidoException(
                "Não é possível ativar uma cobertura de um plano inválido, verifique antes de proceder");}

        this.ativo = true;}
  
}
