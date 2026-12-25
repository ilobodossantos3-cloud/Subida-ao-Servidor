// Módulo: rootaccess.model.Board
// Propósito: Representa o tabuleiro e os seus efeitos.
// Aluno: A - Igor Santos (30016495)
// Revisor: equipa

package rootaccess.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Board {

    public static final int SIZE = 50;

    private static final String[] NAMES = {
        "Internet", "Router doméstico", "Wi-Fi do café", "Exploit encontrado", "Fórum anónimo",
        "Servidor proxy", "DNS público", "Credenciais fracas", "Rede Tor", "Gateway da NexaCorp",
        "Firewall perimetral", "Servidor web", "Formulário de login", "API exposta", "Servidor de email",
        "Vulnerabilidade zero-day", "Balanceador de carga", "Honeypot da DMZ", "Servidor FTP", "VPN de acesso remoto",
        "Portátil do estagiário", "Privilege escalation", "Impressora de rede", "Partilha de ficheiros", "Firewall interna",
        "Intranet", "Servidor de impressão", "Pass-the-hash", "Switch interno", "Honeypot interno",
        "Base de dados", "SQL injection", "Cluster de backups", "Servidor de logs", "Firewall de aplicação",
        "Kerberoasting", "Hipervisor", "Servidor de aplicações", "Rack de armazenamento", "Honeypot do datacenter",
        "Golden ticket", "Cofre de chaves", "Controlador de domínio", "Firewall do núcleo", "Consola de administração",
        "Servidor de certificados", "Servidor de auditoria", "Gestor de segredos", "Porta do Root", "Root"
    };

    private static final int[][] ADVANCES = {
        {4, 13}, {8, 21}, {16, 27}, {22, 34}, {28, 39}, {32, 43}, {36, 46}, {41, 48}
    };
    private static final int[][] FIREWALLS = {{11, 2}, {25, 14}, {35, 24}, {44, 33}};
    private static final int[][] HONEYPOTS = {{18, 6}, {30, 19}, {40, 29}};

    private final List<Cell> cells = new ArrayList<>();

    /** Cria as casas do tabuleiro e verifica a consistência dos destinos dos efeitos. */
    public Board() {
        for (int n = 1; n <= SIZE; n++) {
            cells.add(createCell(n));
        }
        validate();
    }

    /** Cria a casa adequada ao número, consultando as tabelas de efeitos. */
    private static Cell createCell(int n) {
        String name = NAMES[n - 1];
        for (int[] a : ADVANCES) {
            if (a[0] == n) return new AdvanceCell(n, name, a[1]);
        }
        for (int[] f : FIREWALLS) {
            if (f[0] == n) return new ReturnCell(n, name, ReturnCell.Kind.FIREWALL, f[1]);
        }
        for (int[] h : HONEYPOTS) {
            if (h[0] == n) return new ReturnCell(n, name, ReturnCell.Kind.HONEYPOT, h[1]);
        }
        return new NormalCell(n, name);
    }

    /** Impede que um efeito encaminhe o jogador para outra casa com efeito. */
    private void validate() {
        for (Cell c : cells) {
            if (c instanceof Effect e && getCell(e.getDestination()).hasEffect()) {
                throw new IllegalStateException(
                        "O destino da casa " + c.getNumber() + " é uma casa de efeito");
            }
        }
    }

    public Cell getCell(int number) {
        if (number < 1 || number > SIZE) {
            throw new IllegalArgumentException("Casa inexistente: " + number);
        }
        return cells.get(number - 1);
    }

    public List<Cell> getCells() { return Collections.unmodifiableList(cells); }

    public boolean isFirewall(int position) {
        if (position < 1 || position > SIZE) {
            return false;
        }
        Cell cell = cells.get(position - 1);
        return cell instanceof ReturnCell returnCell
                && returnCell.getKind() == ReturnCell.Kind.FIREWALL;
    }

    /** Aplica um redirecionamento, deixando as firewalls à espera de resposta. */
    public int applyEffect(int position) {
        if (position == 0) {
            return 0;
        }
        // A firewall aguarda uma resposta e não aplica o recuo como um efeito normal.
        if (isFirewall(position)) {
            return position;
        }
        return getCell(position).redirect();
    }

    public int countEffects() {
        int total = 0;
        for (Cell c : cells) {
            if (c.hasEffect()) total++;
        }
        return total;
    }
}