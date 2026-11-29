package exceptions;

// quando o login da errado (senha errada, usuario nao existe ou conta bloqueada)
public class LoginInvalidoException extends RegraNegocioException {

    public LoginInvalidoException(String mensagem) {
        super(mensagem);}}
