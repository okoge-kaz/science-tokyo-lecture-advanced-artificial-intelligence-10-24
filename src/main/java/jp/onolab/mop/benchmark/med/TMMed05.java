package jp.onolab.mop.benchmark.med;

public class TMMed05 extends TMMed {

	public TMMed05(int dimension, int objective) {
		super(dimension, objective);
	}

	@Override
	protected double p(int i) {
		return 0.5;
	}

}
