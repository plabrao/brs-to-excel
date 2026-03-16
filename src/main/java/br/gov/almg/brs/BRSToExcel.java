/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.gov.almg.brs;


import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

/**
 *
 * @author m25069
 */
public class BRSToExcel {

    public final static String EXPRESSAO_REGULAR_PARAGRAFO = "^\\.\\.(.+):$",
                               PADRAO_INICIO_REGISTRO = "*** BRS DOCUMENT BOUNDARY ***";

    public static void main(String args[]) {

        if (args.length != 2) {
            System.out.println("Devem ser informados dois parâmetros");
            System.exit(1);
        }

        List<Map<String, String>> registros = processar(args[0]);

        System.out.println(String.format("Arquivo de entrada: %s", args[0]));
        System.out.println(String.format("Foram encontrados %d registros.", registros.size()));
        System.out.println(String.format("Arquivo de saída: %s", args[1]));
        salvarCSV(registros, args[1]);

    }

    private static List<Map<String, String>> processar(String fileOrigem) {
        try {
            // Crie um objeto File para representar o arquivo
            File arquivo = new File(fileOrigem);

            // Crie um FileReader para ler o arquivo
            FileInputStream arquivoInput = new FileInputStream(fileOrigem);
            InputStreamReader inputStreamReader = new InputStreamReader(arquivoInput, "Cp1252");

            // Crie um BufferedReader para ler o arquivo de forma eficiente
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

            Pattern patternParagrafo = Pattern.compile(EXPRESSAO_REGULAR_PARAGRAFO);

            String linha;
            String nomeParagrafo = null;
            Map<String, String> registroAtual = null;
            List<Map<String, String>> result = new ArrayList<>();

            while ((linha = bufferedReader.readLine()) != null) {

                if(linha != null) {

                    if(linha.toUpperCase().equals(PADRAO_INICIO_REGISTRO)) {
                        registroAtual = new HashMap<>();
                        result.add(registroAtual);
                    } else {
                        Matcher matcher = patternParagrafo.matcher(linha);

                        //É um nome de parágrafo
                        if (matcher.find()) {
                            nomeParagrafo = matcher.group(0);
                        } else {
                            if(registroAtual != null) {
                                if(registroAtual.containsKey(nomeParagrafo)) {
                                    registroAtual.put(nomeParagrafo, registroAtual.get(nomeParagrafo) + "\n" + linha);
                                } else {
                                    registroAtual.put(nomeParagrafo, linha);
                                }
                            }
                        }
                    }
                }
            }

            // Feche o BufferedReader e o FileReader
            bufferedReader.close();
            inputStreamReader.close();

            return result;
        } catch (IOException e) {
            // Lida com exceções de E/S, como quando o arquivo não é encontrado
            e.printStackTrace();
            return null;
        }
    }

    private static void salvarCSV(List<Map<String, String>> dados, String fileOut) {
        try {
            // Criar um FileWriter para escrever no arquivo CSV
            BufferedWriter fileWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileOut), StandardCharsets.UTF_8));

            // Configurar o formato CSV
            String[] colunas = dados.get(0).keySet().toArray(new String[0]);
            CSVFormat csvFormat = CSVFormat.DEFAULT.withHeader(colunas);

            // Criar um CSVPrinter
            CSVPrinter csvPrinter = new CSVPrinter(fileWriter, csvFormat);

            // Escrever os dados no arquivo CSV
            for (Map<String, String> linha : dados) {
                Object[] linhaCSV = new Object[colunas.length];

                for (int i = 0; i < colunas.length; i++) {
                    String coluna = colunas[i];
                    linhaCSV[i] = linha.containsKey(coluna) ? linha.get(coluna) : "";
                }
                csvPrinter.printRecord(linhaCSV);
            }

            // Fechar o CSVPrinter e o FileWriter
            csvPrinter.close();
            fileWriter.close();

            System.out.println("Arquivo CSV gerado com sucesso: " + fileOut);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
