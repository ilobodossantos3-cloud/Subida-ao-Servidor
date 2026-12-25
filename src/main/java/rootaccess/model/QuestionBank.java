// Módulo: rootaccess.model.QuestionBank
// Propósito: Armazena as perguntas das firewalls.
// Aluno: D - Gonçalo Veríssimo
// Revisor: equipa

package rootaccess.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class QuestionBank {

    private final Map<Integer, List<FirewallQuestion>> questions = new LinkedHashMap<>();
    private final Map<Integer, Integer> nextIndex = new LinkedHashMap<>();

    public QuestionBank() {
        add(new FirewallQuestion(
                11,
                "Qual é a função principal de uma DMZ numa rede empresarial?",
                List.of(
                        "Guardar as cópias de segurança da empresa.",
                        "Isolar os serviços expostos à Internet do resto da rede interna.",
                        "Aumentar a velocidade das ligações internas.",
                        "Substituir por completo o firewall perimetral."
                ),
                1,
                "A DMZ é uma zona intermédia onde ficam os serviços públicos; "
                        + "se um deles for comprometido, a rede interna continua separada."
        ));

        add(new FirewallQuestion(
                25,
                "Que técnica permite autenticar num servidor com o hash NTLM de outra conta, "
                        + "sem descobrir a palavra-passe?",
                List.of(
                        "Pass-the-hash",
                        "SQL injection",
                        "ARP spoofing",
                        "DNS tunneling"
                ),
                0,
                "O Pass-the-hash reutiliza diretamente o hash da palavra-passe, "
                        + "por isso roubar o hash é tão perigoso como roubar a password."
        ));

        add(new FirewallQuestion(
                35,
                "Um firewall de aplicação bloqueia pedidos com o texto ' OR '1'='1. "
                        + "Que ataque está a mitigar?",
                List.of(
                        "Phishing por email",
                        "Cross-site scripting (XSS)",
                        "SQL injection",
                        "Negação de serviço distribuída (DDoS)"
                ),
                2,
                "O fragmento ' OR '1'='1 tenta transformar uma condição em sempre verdadeira; "
                        + "é a assinatura clássica de uma injeção de SQL."
        ));

        add(new FirewallQuestion(
                44,
                "No Kerberos, o que é um Golden Ticket?",
                List.of(
                        "Um ticket de serviço legítimo emitido pelo KDC.",
                        "Um TGT forjado com o hash da conta krbtgt, que dá acesso persistente ao domínio.",
                        "Um certificado digital emitido para o controlador de domínio.",
                        "Um registo de auditoria assinado pelo servidor Root."
                ),
                1,
                "Com o hash do krbtgt é possível forjar um TGT válido para qualquer utilizador; "
                        + "por isso essa conta deve ser protegida e a sua palavra-passe trocada duas vezes."
        ));
    }

    private void add(FirewallQuestion question) {
        questions.computeIfAbsent(question.getFirewallCell(), cell -> new ArrayList<>())
                .add(question);
        nextIndex.putIfAbsent(question.getFirewallCell(), 0);
    }

    /** Devolve a próxima pergunta daquela firewall, percorrendo o banco em ciclo. */
    public FirewallQuestion nextFor(int firewallCell) {
        List<FirewallQuestion> bank = questions.get(firewallCell);
        if (bank == null || bank.isEmpty()) {
            throw new IllegalStateException("Sem pergunta para a firewall " + firewallCell);
        }
        int index = nextIndex.getOrDefault(firewallCell, 0);
        FirewallQuestion question = bank.get(index % bank.size());
        nextIndex.put(firewallCell, (index + 1) % bank.size());
        return question;
    }

    public boolean hasQuestion(int firewallCell) {
        List<FirewallQuestion> bank = questions.get(firewallCell);
        return bank != null && !bank.isEmpty();
    }

    public List<FirewallQuestion> getQuestionsFor(int firewallCell) {
        return Collections.unmodifiableList(
                questions.getOrDefault(firewallCell, Collections.emptyList()));
    }

    public int size() {
        int total = 0;
        for (List<FirewallQuestion> bank : questions.values()) {
            total += bank.size();
        }
        return total;
    }
}