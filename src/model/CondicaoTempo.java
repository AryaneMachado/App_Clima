package model;

import java.util.HashMap;
import java.util.Map;

// Siglas de condição do tempo da API do INPE/CPTEC (http://servicos.cptec.inpe.br/XML/).
public enum CondicaoTempo {

	EC("ec", "Encoberto com Chuvas Isoladas", Categoria.CHUVA),
	CI("ci", "Chuvas Isoladas", Categoria.CHUVA),
	C("c", "Chuva", Categoria.CHUVA),
	IN("in", "Instável", Categoria.NUBLADO),
	PP("pp", "Poss. de Pancadas de Chuva", Categoria.CHUVA),
	CM("cm", "Chuva pela Manhã", Categoria.CHUVA),
	CN("cn", "Chuva a Noite", Categoria.CHUVA),
	PT("pt", "Pancadas de Chuva a Tarde", Categoria.CHUVA),
	PM("pm", "Pancadas de Chuva pela Manhã", Categoria.CHUVA),
	NP("np", "Nublado e Pancadas de Chuva", Categoria.CHUVA),
	PC("pc", "Pancadas de Chuva", Categoria.CHUVA),
	PN("pn", "Parcialmente Nublado", Categoria.PARCIALMENTE_NUBLADO),
	CV("cv", "Chuvisco", Categoria.CHUVA),
	CH("ch", "Chuvoso", Categoria.CHUVA),
	T("t", "Tempestade", Categoria.TEMPESTADE),
	PS("ps", "Predomínio de Sol", Categoria.SOL),
	E("e", "Encoberto", Categoria.NUBLADO),
	N("n", "Nublado", Categoria.NUBLADO),
	CL("cl", "Céu Claro", Categoria.SOL),
	NV("nv", "Nevoeiro", Categoria.NEVOEIRO),
	G("g", "Geada", Categoria.GEADA),
	NE("ne", "Neve", Categoria.NEVE),
	ND("nd", "Não Definido", Categoria.INDEFINIDO),
	PNT("pnt", "Pancadas de Chuva a Noite", Categoria.CHUVA),
	PSC("psc", "Possibilidade de Chuva", Categoria.CHUVA),
	PCM("pcm", "Possibilidade de Chuva pela Manhã", Categoria.CHUVA),
	PCT("pct", "Possibilidade de Chuva a Tarde", Categoria.CHUVA),
	PCN("pcn", "Possibilidade de Chuva a Noite", Categoria.CHUVA),
	NPT("npt", "Nublado com Pancadas a Tarde", Categoria.CHUVA),
	NPN("npn", "Nublado com Pancadas a Noite", Categoria.CHUVA),
	NCN("ncn", "Nublado com Poss. de Chuva a Noite", Categoria.CHUVA),
	NCT("nct", "Nublado com Poss. de Chuva a Tarde", Categoria.CHUVA),
	NCM("ncm", "Nubl. c/ Poss. de Chuva pela Manhã", Categoria.CHUVA),
	NPM("npm", "Nublado com Pancadas pela Manhã", Categoria.CHUVA),
	NPP("npp", "Nublado com Possibilidade de Chuva", Categoria.CHUVA),
	VN("vn", "Variação de Nebulosidade", Categoria.PARCIALMENTE_NUBLADO),
	CT("ct", "Chuva a Tarde", Categoria.CHUVA),
	PPN("ppn", "Poss. de Panc. de Chuva a Noite", Categoria.CHUVA),
	PPT("ppt", "Poss. de Panc. de Chuva a Tarde", Categoria.CHUVA),
	PPM("ppm", "Poss. de Panc. de Chuva pela Manhã", Categoria.CHUVA);

	public enum Categoria {
		SOL, NUBLADO, PARCIALMENTE_NUBLADO, CHUVA, TEMPESTADE, NEVE, NEVOEIRO, GEADA, INDEFINIDO
	}

	private final String sigla;
	private final String descricao;
	private final Categoria categoria;

	private static final Map<String, CondicaoTempo> POR_SIGLA = new HashMap<>();
	static {
		for (CondicaoTempo c : values()) {
			POR_SIGLA.put(c.sigla, c);
		}
	}

	CondicaoTempo(String sigla, String descricao, Categoria categoria) {
		this.sigla = sigla;
		this.descricao = descricao;
		this.categoria = categoria;
	}

	public String getSigla() {
		return sigla;
	}

	public String getDescricao() {
		return descricao;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	// Sigla desconhecida retorna ND em vez de lançar exceção.
	public static CondicaoTempo porSigla(String sigla) {
		if (sigla == null) {
			return ND;
		}
		CondicaoTempo c = POR_SIGLA.get(sigla.trim().toLowerCase());
		return c != null ? c : ND;
	}
}
