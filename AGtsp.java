import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class AGtsp {

    ArrayList<Cidade> cidades = new ArrayList<>();
    private int tamPopulacao;
    private int tamCromossomo = 0;
    private int probMutacao;
    private int qtdeCruzamentos;
    private int numeroGeracoes;
    private ArrayList<ArrayList<Cidade>> populacao = new ArrayList<>();
    private ArrayList<Integer> roletaVirtual = new ArrayList<>();

    public AGtsp(int tamPopulacao, int probMutacao, int qtdeCruzamentos, int numeroGeracoes) {
        this.tamPopulacao = tamPopulacao;
        this.probMutacao = probMutacao;
        this.qtdeCruzamentos = qtdeCruzamentos;
        this.numeroGeracoes = numeroGeracoes;
    }

    public void executar() {
        criarPopulacao();

        for (int i = 0; i < this.numeroGeracoes; i++) {
            System.out.println("Geracao " + i);
            mostraPopulacao();
            operadoresGeneticos();
            novaPopulacao();

        }

        int melhor = obterMelhor(); 
        System.out.println("\nMelhor solução encontrada:");
        mostrarRota(populacao.get(melhor));
    }

    public void carregarCidades(String arquivo) {
        String linha;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(arquivo), "UTF-8"))) {
            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split(",");
                String nome = dados[0].trim();
                double x = Double.parseDouble(dados[1]);
                double y = Double.parseDouble(dados[2]);
                Cidade cidade = new Cidade(nome, x, y);
                cidades.add(cidade); // você deve criar a lista cidades: ArrayList<Cidade>
                System.out.println("Carregada: " + cidade);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private ArrayList<Cidade> criarCromossomo() {
        ArrayList<Cidade> cromossomo = new ArrayList<>(this.cidades); 
        Collections.shuffle(cromossomo); // 
        return cromossomo;
    }

    private void criarPopulacao() {
        this.populacao.clear();
        for (int i = 0; i < this.tamPopulacao; i++) {
            ArrayList<Cidade> cromossomo = criarCromossomo();
            this.populacao.add(cromossomo);
        }
    }

    private void mostraPopulacao() {
        for (int i = 0; i < this.populacao.size(); i++) {
            // mostrar indivíduo, fitness e distância total
            ArrayList<Cidade> cromossomo = this.populacao.get(i);
            System.out.println("Indivíduo " + i + ": " + cromossomo + " | Fitness: " + fitness(cromossomo) + " | Distância total: " + (1.0 / fitness(cromossomo)));
        }
        System.out.println("-------------------------------");
    }

    private double fitness(ArrayList<Cidade> cromossomo) {
        double distanciaTotal = 0;

        for(int i = 0; i < cromossomo.size(); i++){
            Cidade cidade = cromossomo.get(i);
            Cidade proximaCidade = cromossomo.get((i + 1) % cromossomo.size()); //mod vai retornar o valor do indice mais 1, se for maior que o tamanho da lista, vai voltar para o 0
            distanciaTotal += cidade.distanciaPara(proximaCidade);
        }

        // Quanto menor a distância, melhor, assim retornar o inverso.
        return (1.0 / distanciaTotal);
    }

    //------------------------------
    private void gerarRoleta() {
        this.roletaVirtual.clear();
        for (int i = 0; i < this.populacao.size(); i++) {
            double nota = fitness(populacao.get(i)) * 10000;
            for (int j = 0; j <= nota; j++) {
                roletaVirtual.add(i);
            }
        }
    }


    private int roleta() {
        Random r = new Random();
        int sorteado = r.nextInt(roletaVirtual.size());
        return roletaVirtual.get(sorteado);
    }
//------------------------------

    public ArrayList<ArrayList<Cidade>> cruzamentoPMX(ArrayList<Cidade> pai1, ArrayList<Cidade> pai2) {
        int tamanho = pai1.size();
        Random rand = new Random();

        // Gerar dois pontos de corte distintos
        int corte1 = rand.nextInt(tamanho);
        int corte2;
        do {
            corte2 = rand.nextInt(tamanho);
        } while (corte2 == corte1);
        if (corte1 > corte2) {
            int temp = corte1;
            corte1 = corte2;
            corte2 = temp;
        }

        // Inicializar filhos com valores nulos
        ArrayList<Cidade> filho1 = new ArrayList<>(Collections.nCopies(tamanho, null));
        ArrayList<Cidade> filho2 = new ArrayList<>(Collections.nCopies(tamanho, null));

        // Copiar segmento entre os cortes
        for (int i = corte1; i <= corte2; i++) {
            filho1.set(i, pai2.get(i));
            filho2.set(i, pai1.get(i));
        }

        // Preencher o restante dos genes respeitando a permutação
        preencherPMX(filho1, pai1, pai2);
        preencherPMX(filho2, pai2, pai1);

        // Retornar os filhos
        ArrayList<ArrayList<Cidade>> filhos = new ArrayList<>();
        filhos.add(filho1);
        filhos.add(filho2);
        return filhos;
    }

    private void preencherPMX(ArrayList<Cidade> filho, ArrayList<Cidade> paiDeOrigem, ArrayList<Cidade> paiDoSegmento) {
        for (int i = 0; i < paiDeOrigem.size(); i++) {
            if (filho.get(i) == null) {
                Cidade geneAInserir = paiDeOrigem.get(i);
                while (filho.contains(geneAInserir)) {
                    int indexNoPaiSegmento = paiDoSegmento.indexOf(geneAInserir);
                    geneAInserir = paiDeOrigem.get(indexNoPaiSegmento);
                }
                filho.set(i, geneAInserir);
            }
        }
    }

    private void mutacao(ArrayList<Cidade> cromossomo) {
        Random rand = new Random();
        int chance = rand.nextInt(100);
        if (chance < this.probMutacao) {
            int index1 = rand.nextInt(cromossomo.size());
            int index2 = rand.nextInt(cromossomo.size());
            Collections.swap(cromossomo, index1, index2);
        }
    }

    private int obterMelhor() {
        int melhor = 0;
        for (int i = 0; i < this.populacao.size(); i++) {
            ArrayList<Cidade> cromossomo = this.populacao.get(i);
            if (fitness(cromossomo) > fitness(this.populacao.get(melhor))) {
                melhor = i;
            }
        }
        return melhor;
    }

    private int obterPior() {
        int pior = 0;

        for (int i = 0; i < this.populacao.size(); i++) {
            ArrayList<Cidade> cromossomo = this.populacao.get(i);
            if (fitness(cromossomo) < fitness(this.populacao.get(pior))) {
                pior = i;
            }
        }
        return pior;
    }

    private void novaPopulacao() {
        for (int i = 0; i < this.qtdeCruzamentos; i++) {
            this.populacao.remove(obterPior());
            this.populacao.remove(obterPior());
        }
    }

    private void operadoresGeneticos() {
        ArrayList<Cidade> f1, f2;
        ArrayList<ArrayList<Cidade>> filhos;
        gerarRoleta();
        for (int i = 0; i < this.qtdeCruzamentos; i++) {
            filhos = cruzamentoPMX(populacao.get(roleta()), populacao.get(roleta()));
            f1 = filhos.get(0);
            f2 = filhos.get(1);
            mutacao(f1);
            mutacao(f2);
            populacao.add(f1);
            populacao.add(f2);
        }

    }

    private void mostrarRota(ArrayList<Cidade> rota) {
        System.out.println("Rota: \n" );
        for (Cidade cidade : rota) {
            System.out.print(cidade.getNome() + " -> ");
        }
        System.out.println(rota.get(0).getNome()); //
        System.out.println("Distância total: " + String.format("%.2f", (1.0 / fitness(rota))));
    }

    public static void main(String[] args) {
        AGtsp ag = new AGtsp(50, 5, 10, 100); // população, mutação, cruzamentos, gerações
        ag.carregarCidades("cidades.csv"); // caminho do arquivo CSV
        ag.executar();
        //ag.criarPopulacao();
        //ag.mostraPopulacao();
    }

}
