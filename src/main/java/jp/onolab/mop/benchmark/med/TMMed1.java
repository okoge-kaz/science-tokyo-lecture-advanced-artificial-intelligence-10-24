package jp.onolab.mop.benchmark.med;

public class TMMed1 extends TMMed {

	public TMMed1(int dimension, int objective) {
		super(dimension, objective);
	}

	@Override
	protected double p(int i) {
		return 1.0;
	}

}
