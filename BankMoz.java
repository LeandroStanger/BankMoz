import java.util.Scanner;
import java.util.InputMismatchException;
import java.util.ArrayList;
import java.util.HashMap;

public class BankMoz {
    private static final Scanner sc = new Scanner(System.in);
    private static final ArrayList<Conta> contas = new ArrayList<>();
    private static final HashMap<String, Conta> mapaContas = new HashMap<>();

    public static void main(String[] args) {
        carregarDadosExemplo();
        int opcao;
        do {
            System.out.println("\n=== BankMoz ===");
            System.out.println("1 - Depositar");
            System.out.println("2 - Levantar");
            System.out.println("3 - Consultar saldo");
            System.out.println("4 - Listar todas as contas");
            System.out.println("5 - Aplicar juro mensal (poupança)");
            System.out.println("6 - Adicionar nova conta");
            System.out.println("0 - Sair");
            System.out.print("Opção: ");
            try {
                opcao = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida. Insira um número.");
                sc.nextLine();
                opcao = -1;
                continue;
            }

            switch (opcao) {
                case 1 -> operarDeposito();
                case 2 -> operarLevantamento();
                case 3 -> operarConsulta();
                case 4 -> listarContas();
                case 5 -> aplicarJuroTodasPoupancas();
                case 6 -> adicionarConta();
                case 0 -> System.out.println("Até breve!");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
        sc.close();
    }

    private static void carregarDadosExemplo() {
        try {
            Conta c1 = new ContaCorrente("Ana Sitoe", "000123", 1500, 500);
            Conta c2 = new ContaPoupanca("Carlos Mendes", "000456", 2000, 0.05);
            contas.add(c1);
            contas.add(c2);
            mapaContas.put(c1.getNumero(), c1);
            mapaContas.put(c2.getNumero(), c2);
        } catch (ValorInvalidoException e) {
            System.out.println("Erro ao criar contas de exemplo: " + e.getMessage());
        }
    }

    private static Conta procurarContaPorNumero() {
        System.out.print("Número da conta (6 dígitos): ");
        String num = sc.nextLine().trim();
        Conta c = mapaContas.get(num);
        if (c == null) {
            System.out.println("Conta não encontrada.");
        }
        return c;
    }

    private static void operarDeposito() {
        Conta c = procurarContaPorNumero();
        if (c == null) return;
        System.out.print("Valor a depositar: ");
        double valor = lerDouble();
        try {
            c.depositar(valor);
            System.out.printf("Depósito efetuado. Novo saldo: %.2f MT\n", c.getSaldo());
        } catch (ValorInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void operarLevantamento() {
        Conta c = procurarContaPorNumero();
        if (c == null) return;
        System.out.print("Valor a levantar: ");
        double valor = lerDouble();
        try {
            c.levantar(valor);
            System.out.printf("Levantamento efetuado. Novo saldo: %.2f MT\n", c.getSaldo());
        } catch (ValorInvalidoException | SaldoInsuficienteException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void operarConsulta() {
        Conta c = procurarContaPorNumero();
        if (c == null) return;
        System.out.println(c.gerarExtracto());
        if (c instanceof Tributavel) {
            double imposto = ((Tributavel) c).calcularImposto();
            System.out.printf("Imposto sobre juro (se aplicável): %.2f MT\n", imposto);
        }
    }

    private static void listarContas() {
        if (contas.isEmpty()) {
            System.out.println("Nenhuma conta registada.");
            return;
        }
        System.out.println("\n=== LISTA DE CONTAS ===");
        System.out.printf("%-10s | %-20s | %s\n", "Número", "Titular", "Saldo");
        System.out.println("-".repeat(50));
        for (Conta c : contas) {
            System.out.println(c.gerarExtracto());
        }
    }

    private static void aplicarJuroTodasPoupancas() {
        boolean houve = false;
        for (Conta c : contas) {
            if (c instanceof ContaPoupanca) {
                double juro = c.calcularJuroMensal();
                try {
                    c.depositar(juro);
                    System.out.printf("Juro de %.2f MT aplicado à conta %s\n", juro, c.getNumero());
                } catch (ValorInvalidoException e) {
                    System.out.println("Erro ao aplicar juro: " + e.getMessage());
                }
                houve = true;
            }
        }
        if (!houve) System.out.println("Não há contas poupança.");
    }

    private static void adicionarConta() {
        System.out.print("Titular: ");
        String titular = sc.nextLine().trim();
        System.out.print("Número da conta (6 dígitos): ");
        String numero = sc.nextLine().trim();
        if (!numero.matches("\\d{6}")) {
            System.out.println("Número inválido. Deve ter 6 dígitos.");
            return;
        }
        if (mapaContas.containsKey(numero)) {
            System.out.println("Já existe uma conta com esse número.");
            return;
        }
        System.out.print("Saldo inicial: ");
        double saldo = lerDouble();
        System.out.print("Tipo (C - Corrente, P - Poupança): ");
        String tipo = sc.nextLine().trim().toUpperCase();

        Conta nova;
        try {
            if (tipo.equals("C")) {
                System.out.print("Limite de descoberto: ");
                double limite = lerDouble();
                nova = new ContaCorrente(titular, numero, saldo, limite);
            } else if (tipo.equals("P")) {
                System.out.print("Taxa de juro mensal (ex: 0.05 para 5%%): ");
                double taxa = lerDouble();
                nova = new ContaPoupanca(titular, numero, saldo, taxa);
            } else {
                System.out.println("Tipo inválido.");
                return;
            }
            contas.add(nova);
            mapaContas.put(numero, nova);
            System.out.println("Conta criada com sucesso.");
        } catch (ValorInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static double lerDouble() {
        while (true) {
            try {
                double valor = sc.nextDouble();
                sc.nextLine();
                return valor;
            } catch (InputMismatchException e) {
                System.out.print("Valor inválido. Insira um número: ");
                sc.nextLine();
            }
        }
    }
}