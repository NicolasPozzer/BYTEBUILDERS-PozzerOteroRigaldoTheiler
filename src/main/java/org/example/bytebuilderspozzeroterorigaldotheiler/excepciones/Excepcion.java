<<<<<<<< HEAD:src/main/java/org/example/TUTI/excepciones/Excepcion.java
package TUTI.excepciones;

public class Excepcion extends Exception{

	
	/*
	 * Atributo al que está asociado el error
	 */
	private  String atributo;
	
	private String mensaje;
	
	private int statusCode;

	public Excepcion() {
		super();
		
	}

	public Excepcion(String atributo,String mensaje,int statusCode) {
		super();
		this.mensaje = mensaje;
		this.atributo = atributo;
		this.statusCode = statusCode;
	}

	
========
package org.example.bytebuilderspozzeroterorigaldotheiler.excepciones;

public class Excepcion extends Exception {

	private String atributo;
	private String mensaje;
	private int statusCode;


	public Excepcion() {
		super();
	}


	public Excepcion(String atributo, String mensaje, int statusCode) {

		super(mensaje);

		this.atributo = atributo;
		this.mensaje = mensaje;
		this.statusCode = statusCode;
	}


	public String getAtributo() {
		return atributo;
	}

	public void setAtributo(String atributo) {
		this.atributo = atributo;
	}

>>>>>>>> origin/s03-incidentes-otero:src/main/java/org/example/bytebuilderspozzeroterorigaldotheiler/excepciones/Excepcion.java
	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}

	public int getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(int statusCode) {
		this.statusCode = statusCode;
	}

	@Override
	public String getMessage() {
		return mensaje;
	}
<<<<<<<< HEAD:src/main/java/org/example/TUTI/excepciones/Excepcion.java

	public String getAtributo() {
		return atributo;
	}

	public void setAtributo(String atributo) {
		this.atributo = atributo;
	}
	
	
}
========
}
>>>>>>>> origin/s03-incidentes-otero:src/main/java/org/example/bytebuilderspozzeroterorigaldotheiler/excepciones/Excepcion.java
