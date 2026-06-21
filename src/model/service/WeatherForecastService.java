package model.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class WeatherForecastService {
	
	private static String URL_API_SEVEN_DAYS_BY_CITY = "https://servicos.cptec.inpe.br/XML/cidade/7dias/%d/previsao.xml";
	private static String URL_API_CIDADES = "https://servicos.cptec.inpe.br/XML/listaCidades?city=%s";
	
	private static String fromURL (String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection httpConnection;
        httpConnection = (HttpURLConnection) url.openConnection();
        httpConnection.setRequestMethod("GET");
        httpConnection.setRequestProperty("charset", "UTF-8");
        httpConnection.setReadTimeout(10000); // milisegundos
        httpConnection.setConnectTimeout(15000); // milisegundos
        httpConnection.setDoOutput(true);
        httpConnection.connect();
        
        System.out.println("HTTP status code: " + httpConnection.getResponseCode());
        // A API do CPTEC/INPE responde em ISO-8859-1, independente do header "charset" enviado.
        BufferedReader buffer = new BufferedReader(new InputStreamReader(httpConnection.getInputStream(), StandardCharsets.ISO_8859_1));
        StringBuilder stringBuilder = new StringBuilder();
        
        
        String line;
        while ((line = buffer.readLine()) != null) {
            stringBuilder.append(line + "\n");
        }

        buffer.close();
        httpConnection.disconnect();

        return stringBuilder.toString();
    }
	
	public static String previsoesParaSeteDias(int codCidade) throws IOException {
		String url = String.format(URL_API_SEVEN_DAYS_BY_CITY, codCidade);
		
		return fromURL(url);
	}
	
	public static String cidades(String nomeCidade) throws IOException {
		// A API espera o parâmetro "city" codificado em ISO-8859-1, não em UTF-8.
		String cidadeCodificada = URLEncoder.encode(nomeCidade, StandardCharsets.ISO_8859_1);
	    String url = String.format(URL_API_CIDADES, cidadeCodificada);

	    return fromURL(url);
	}
}
