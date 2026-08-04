public class ContaPoupanca extends Conta implements Tributavel {
    private double taxaJuro;

    public ContaPoupanca(String titular, String numero, double saldoInicial, double taxaJuro)
            throws ValorInvalidoException {
        super(titular, numero, saldoInicial);
        if (taxaJuro < 0) throw new ValorInvalidoException("Taxa de juro não pode ser negativa.");
        this.taxaJuro = taxaJuro;
    }

    @Override
    public void levantar(double valor) throws ValorInvalidoException, SaldoInsuficienteException {
        if (valor <= 0) throw new ValorInvalidoException("Valor de levantamento deve ser positivo.");
        if (valor > getSaldo()) throw new SaldoInsuficienteException("Saldo insuficiente para levantamento.");
        ajustarSaldo(-valor);
    }

    @Override
    public double calcularJuroMensal() {
        return getSaldo() * taxaJuro;
    }

    @Override
    public double calcularImposto() {
        return calcularJuroMensal() * 0.20;
    }

    public double getTaxaJuro() { return taxaJuro; }
}