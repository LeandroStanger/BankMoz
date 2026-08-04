public class ContaCorrente extends Conta {
    private double limiteDescoberto;

    public ContaCorrente(String titular, String numero, double saldoInicial, double limiteDescoberto)
            throws ValorInvalidoException {
        super(titular, numero, saldoInicial);
        if (limiteDescoberto < 0) throw new ValorInvalidoException("Limite de descoberto não pode ser negativo.");
        this.limiteDescoberto = limiteDescoberto;
    }

    @Override
    public void levantar(double valor) throws ValorInvalidoException, SaldoInsuficienteException {
        if (valor <= 0) throw new ValorInvalidoException("Valor de levantamento deve ser positivo.");
        if (getSaldo() - valor < -limiteDescoberto)
            throw new SaldoInsuficienteException("Saldo insuficiente (limite de descoberto excedido).");
        ajustarSaldo(-valor);
    }

    @Override
    public double calcularJuroMensal() {
        return 0;
    }

    public double getLimiteDescoberto() { return limiteDescoberto; }
}