package jp.onolab.mop.benchmark.med; 

public class TMSkewMed extends TMMed {

	public TMSkewMed(int dimension, int objective) {
		super(dimension, objective);
	}

	@Override
	protected double p(int i) {
		return Math.exp(2.0 * i / (fObjective-1.0) - 1.0);
	}

}
