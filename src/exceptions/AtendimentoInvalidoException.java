package exceptions;

public class AtendimentoInvalidoException extends RuntimeException {

    public AtendimentoInvalidoException(String mensagem) {
        super(mensagem);
    }
}