module App_Clima {
	requires java.desktop;
	requires xstream;

	opens model to xstream;
}