package br.unirio;

public class Main
{
	public static void main(String args[])
	{
		OrdenacaoTopologica ord = new OrdenacaoTopologica();
		
		String nomeEntrada = "teste.txt";
		
		ord.realizaLeitura(nomeEntrada);
		
		if(!ord.executa()) {
			System.out.println("O conjunto nao é parcialmente ordenado.");
		} else {
			System.out.println("O conjunto é parcialmente ordenado.");
		}
		
		System.out.println();
		
		
		
		int nVertices = 10;
		int nAresta = -1;
		
		if( nAresta == -1) {nAresta = nVertices * (nVertices - 1)/2;}
		
		//long t = ord.executarTesteGrafo(nVertices, nAresta);
		long t = ord.executarTesteGrafoLeitura(nVertices, nAresta);
		
		
		
		//System.out.print("Grafo de " + nVertices + " vértices e de " + nAresta + " arestas " + t + " ms");
		
		System.out.print("Grafo de " + nVertices + " vértices e de " + nAresta + " arestas tempo de leitura de " + t + " ms");
		
		
		
		
	}
}
