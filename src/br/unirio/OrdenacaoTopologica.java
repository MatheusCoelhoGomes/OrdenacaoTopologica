package br.unirio;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;

public class OrdenacaoTopologica
{
	private class Elo
	{
		/* Identifica��o do elemento. */
		public int chave;
		
		/* N�mero de predecessores. */
		public int contador;
		
		/* Aponta para o pr�ximo elo da lista. */
		public Elo prox;
		
		/* Aponta para o primeiro elemento da lista de sucessores. */
		public EloSuc listaSuc;
		
		public Elo()
		{
			prox = null;
			contador = 0;
			listaSuc = null;
		}
		
		public Elo(int chave, int contador, Elo prox, EloSuc listaSuc)
		{
			this.chave = chave;
			this.contador = contador;
			this.prox = prox;
			this.listaSuc = listaSuc;
		}
	}
	
	private class EloSuc
	{
		/* Aponta para o elo que � sucessor. */
		public Elo id;
		
		/* Aponta para o pr�ximo elemento. */
		public EloSuc prox;
		
		public EloSuc()
		{
			id = null;
			prox = null;
		}
		
		public EloSuc(Elo id, EloSuc prox)
		{
			this.id = id;
			this.prox = prox;
		}
	}


	/* Ponteiro (refer�ncia) para primeiro elemento da lista. */
	private Elo prim;
	
	/* N�mero de elementos na lista. */
	private int n;
		
	public OrdenacaoTopologica()
	{
		prim = null;
		n = 0;
	}
	
	
	/* M�todo respons�vel pela leitura do arquivo de entrada. */
	public void realizaLeitura(String nomeEntrada) 
	{
	
		// limpa a lista
		prim = null;
		
		//Try catch para poder usar o scanner(new File())
		try (Scanner arquivo = new Scanner(new File(nomeEntrada))){
			
			while (arquivo.hasNextInt()) {
				
				int x = arquivo.nextInt();
				
				//metodo para inserir na lista
				Elo ant = adicionarLista(x,prim);
				
				// pula < de x < y
				String menorQ = arquivo.next();
				
				int y = arquivo.nextInt();
				//metodo para inserir na lista
				Elo suc = adicionarLista(y,prim);
				
				adicionarListaSuc(ant,suc);
			}
		}
		catch(FileNotFoundException e) {
			System.out.println("Erro, Arquivo não encontrado");
		}
		
	}
	
	
	//metodo para inserir na lista
	private Elo adicionarLista(int chave,Elo p) {
		
		if(prim == null) {
			prim = new Elo(chave, 0 , null, null);
			n++;
			return prim;
		}
		
		if(p.chave == chave) {
			return p;
		}
		
		if(p.prox == null) {
			p.prox = new Elo(chave, 0 , null, null);;
			n++;
			return p.prox;
		}
		
		//retorna o elo ja inserido na lista
		return adicionarLista(chave,p.prox);
		
	}
	
	private void adicionarListaSuc(Elo antecessor ,Elo sucessor) {
		antecessor.listaSuc = new EloSuc(sucessor, antecessor.listaSuc);
	    sucessor.contador++;
	}
	
	/* M�todo para impress�o do estado atual da estrutura de dados. */
	private void debug()
	{
		System.out.println("Debug");
	    Elo p = prim;
	    
	    while (p != null) {
	        System.out.print(p.chave + " predecessores: " + p.contador + ", sucessores: ");
	        EloSuc suc = p.listaSuc;
	        while (suc != null) {
	            System.out.print(suc.id.chave + " -> ");
	            suc = suc.prox;
	        }
	        
	        System.out.println("NULL");
	        p = p.prox;
	    } 
	}
	
	/* M�todo respons�vel por executar o algoritmo. */
	public boolean executa() {
		
		debug();

		Elo zerosInicio = null;
		Elo zerosFim = null;

		// 1. Separa os elementos com contador == 0 reutilizando o ponteiro prox
		Elo p = prim;
		prim = null;
		while (p != null) {
			Elo q = p;
			p = q.prox;

			if (q.contador == 0) {
				q.prox = zerosInicio;
				zerosInicio = q;
				if (zerosFim == null) {
					zerosFim = q;
				}
			}
		}

		// Mantém prim apontando para a lista de elementos com zero predecessores
		prim = zerosInicio;

		// 2. Processa a lista de elementos com contador == 0
		while (prim != null) {
			Elo q = prim;
			prim = prim.prox;
			q.prox = null;
			if (prim == null) {
				zerosFim = null;
			}

			System.out.print(q.chave + " ");
			n--;

			// Percorre a lista de sucessores de q e remove cada EloSuc
			EloSuc antSuc = null;
			EloSuc atualSuc = q.listaSuc;
			while (atualSuc != null) {
				EloSuc proxSuc = atualSuc.prox;
				Elo t = atualSuc.id;

				if (t != null) {
					t.contador--;
					if (t.contador == 0) {
						t.prox = null;
						if (prim == null) {
							prim = t;
							zerosFim = t;
						} else {
							zerosFim.prox = t;
							zerosFim = t;
						}
					}
				}

				// Remove atualSuc da lista de sucessores de q
				if (antSuc == null) {
					q.listaSuc = proxSuc;
				} else {
					antSuc.prox = proxSuc;
				}

				atualSuc = proxSuc;
			}
		}


		// 3. Se n chegou a 0, todos os vértices foram ordenados (é um DAG / ordem parcial)
		if (n == 0) {
			System.out.println("Conjunto é parcialmente ordenado.");
			return true;
		} else {
			
			return false;
		}
	}
	
	public long executarTesteGrafo(int nVertice, int nAresta) {
		
		long total = 0;
		
		gerarGrafo(nVertice ,nAresta);
		
		//gerarGrafoArtificial(nVertice ,nAresta);
		for(int j = 0; j < 10; j++) {
			realizaLeitura("grafo.txt");
			long t0 = System.currentTimeMillis();
			executa();
			long t1 = System.currentTimeMillis();
			total =total + (t1 - t0);
		}
		
		total = total/10;
		
		return total;
		
	}
	
	public long executarTesteGrafoLeitura(int nVertice, int nAresta) {
		
		long total = 0;
		
		gerarGrafo(nVertice ,nAresta);
		
		//gerarGrafoArtificial(nVertice ,nAresta);
		for(int j = 0; j < 10; j++) {
			long t0 = System.currentTimeMillis();
			realizaLeitura("grafo.txt");
			long t1 = System.currentTimeMillis();
			total =total + (t1 - t0);
		}
		
		total = total/10;
		
		return total;
		
	}
	
	public void gerarGrafo(int nVertice ,  int nAresta) {
		
		Random rand = new Random();
		
		long maxAresta = nVertice * (nVertice - 1)/2;
		int[][] ligacao = new int[nVertice][nVertice];
		int[] chaves = new int[nVertice];
		int n = nAresta;
		
		if(nAresta > maxAresta) {
			System.out.print("erro");
			return ;
		}
		
		for (int i = 0; i < nVertice; i++) {
		    chaves[i] = i + 1;
		    
		}
		
		
		while (n > 0) {
	        int x = rand.nextInt(nVertice);
	        int y = rand.nextInt(nVertice - x) + x;

	        if (x != y && ligacao[x][y] == 0) {
	            ligacao[x][y] = 1; 
	            n--;
	        }
	    }
			
		// embaralha (Fisher-Yates)
		for (int i = nVertice - 1; i > 0; i--) {
		    int j = rand.nextInt(i + 1);
		    int temp = chaves[i];
		    chaves[i] = chaves[j];
		    chaves[j] = temp;
		}
		
		
		FileWriter fileWriter = null;
		try {
			fileWriter = new FileWriter("grafo.txt");
			BufferedWriter writer = new BufferedWriter(fileWriter);

			for(int i = 0; i < nVertice; i++) {
				for(int j = i + 1; j < nVertice; j++) {
					if(ligacao[i][j] == 1) {
						writer.write( chaves[i] + " < " + chaves[j] +"\n");
					}
				}
			}		
			writer.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		
	}
	
	
	
}