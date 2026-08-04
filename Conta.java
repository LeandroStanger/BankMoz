public abstract class Conta {
    private String titular;
    private String numero;
    private double saldo;

    public Conta(String titular, String numero, double saldoInicial) throws ValorInvalidoException {
        if (titular == null || titular.trim().isEmpty())
            throw new ValorInvalidoException("Titular não pode ser vazio.");
        if (numero == null || !numero.matches("\\d{6}"))
            throw new ValorInvalidoException("Número da conta deve ter 6 dígitos.");
        if (saldoInicial < 0)
            throw new ValorInvalidoException("Saldo inicial não pode ser negativo.");

        this.titular = titular.trim();
        this.numero = numero;
        this.saldo = saldoInicial;
    }

    public String getTitular() { return titular; }
    public String getNumero() { return numero; }
    public double getSaldo() { return saldo; }

    protected void ajustarSaldo(double delta) {
        this.saldo += delta;
    }

    public void depositar(double valor) throws ValorInvalidoException {
        if (valor <= 0) throw new ValorInvalidoException("Valor de depósito deve ser positivo.");
        ajustarSaldo(valor);
    }

    public abstract void levantar(double valor) throws ValorInvalidoException, SaldoInsuficienteException;

    public abstract double calcularJuroMensal();

    public String gerarExtracto() {
        return String.format("%-10s | %-20s | %,.2f MT", numero, titular, saldo);
    }
}