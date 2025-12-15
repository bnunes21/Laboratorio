package model.dto;

import java.time.LocalDate;

public class RequisicaoExamesDTO {
	
	private int id;
	private int numeropedido;
	private String nome;
	private LocalDate date;
	
	public RequisicaoExamesDTO(int id, int numeropedido, String nome, LocalDate date) {
		super();
		this.id = id;
		this.numeropedido = numeropedido;
		this.nome = nome;
		this.date = date;
	}
	public RequisicaoExamesDTO() {
		super();
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getNumeropedido() {
		return numeropedido;
	}
	public void setNumeropedido(int numeropedido) {
		this.numeropedido = numeropedido;
	}
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public LocalDate getDate() {
		return date;
	}
	public void setDate(LocalDate date) {
		this.date = date;
	}
	
}
