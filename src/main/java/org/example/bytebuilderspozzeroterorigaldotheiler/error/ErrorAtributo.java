<<<<<<<< HEAD:src/main/java/org/example/TUTI/error/ErrorAtributo.java
package TUTI.error;

public class ErrorAtributo {

	
	/**
	 * Atributo al que se asocia el error
	 */
	private String atributo;
	/**
	 * Descripción del error
	 */
	private String error;
	
	public ErrorAtributo(String field, String errorMessage) {
		atributo=field;
		error=errorMessage;
	}
	
	public String getAtributo() {
		return atributo;
	}
	public void setAtributo(String atributo) {
		this.atributo = atributo;
	}
	public String getError() {
		return error;
	}
	public void setError(String error) {
		this.error = error;
	}
	

	
}
========
package org.example.bytebuilderspozzeroterorigaldotheiler.error;

public class ErrorAtributo {

	private String atributo;
	private String error;


	public ErrorAtributo(String atributo, String error) {
		this.atributo = atributo;
		this.error = error;
	}


	public String getAtributo() {
		return atributo;
	}

	public void setAtributo(String atributo) {
		this.atributo = atributo;
	}

	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}
}
>>>>>>>> origin/s03-incidentes-otero:src/main/java/org/example/bytebuilderspozzeroterorigaldotheiler/error/ErrorAtributo.java
