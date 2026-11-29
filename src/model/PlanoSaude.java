package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import exceptions.PlanoInvalidoException;

public class PlanoSaude {

    private Operadora operadora;
    private String nomePlano;
    private String numeroCarteirinha;
    private LocalDate dataValidade;
    private boolean ativo;
    private List<CoberturaPlano> coberturas;

    public PlanoSaude(Operadora operadora, String nomePlano,
                      String numeroCarteirinha, LocalDate dataValidade) {

        if (operadora == null || !operadora.isAtiva()) {
            throw new PlanoInvalidoException(
                "A operadora precisa estar cadastrada e ativa.");}

        if (nomePlano == null || nomePlano.trim().isEmpty()) {
            throw new PlanoInvalidoException(
                "O nome do plano não pode estar vazio.");}

        if (numeroCarteirinha == null ||
            numeroCarteirinha.trim().isEmpty()) {
            throw new PlanoInvalidoException(
                "O número da carteirinha é obrigatório.");}

        if (dataValidade == null) {
            throw new PlanoInvalidoException(
                "A data de validade é obrigatória.");}

        this.operadora = operadora;
        this.nomePlano = nomePlano;
        this.numeroCarteirinha = numeroCarteirinha;
        this.dataValidade = dataValidade;
        this.ativo = true;
        this.coberturas = new ArrayList<>();}

    public Operadora getOperadora() {
        return operadora;}

    public String getNomePlano() {
        return nomePlano;}

    public String getNumeroCarteirinha() {
        return numeroCarteirinha;}

    public LocalDate getDataValidade() {
        return dataValidade;}

    public boolean isAtivo() {
        return ativo;}

    public List<CoberturaPlano> getCoberturas() {
        return Collections.unmodifiableList(coberturas);}

    public boolean verificarValidade() {
    return verificarValidade(LocalDate.now());}

public boolean verificarValidade(LocalDate data) {
    return data != null &&
           ativo &&
           operadora.isAtiva() &&
           !data.isAfter(dataValidade);}

    public void ativar() {
        if (!operadora.isAtiva() ||
            LocalDate.now().isAfter(dataValidade)) {
            throw new PlanoInvalidoException(
                "Não é possível ativar um plano vencido ou de operadora inativa.");}

        this.ativo = true; }

    public void desativar() {
        this.ativo = false;}

    public void adicionarCobertura(CoberturaPlano cobertura) {
        if (cobertura == null) {
            throw new PlanoInvalidoException(
                "A cobertura informada não pode ser nula.");}

        if (cobertura.getPlanoSaude() != this) {
            throw new PlanoInvalidoException(
                "A cobertura pertence a outro plano de saúde.");}

        if (!coberturas.contains(cobertura)) {
            coberturas.add(cobertura);}}

    public boolean consultarCobertura(
            TipoAtendimento tipo,
            String especialidade,
            String procedimento) {

        if (!verificarValidade()) {
            return false;}

        for (CoberturaPlano cobertura : coberturas) {
            if (cobertura.verificarCobertura(
                    tipo, especialidade, procedimento)) {
                return true;}
        }

        return false;}}
