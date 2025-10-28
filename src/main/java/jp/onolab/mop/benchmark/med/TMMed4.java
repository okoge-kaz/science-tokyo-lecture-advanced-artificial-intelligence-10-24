package jp.onolab.mop.benchmark.med;

public class TMMed4 extends TMMed {

	public TMMed4(int dimension, int objective) {
		super(dimension, objective);
	}

	@Override
	protected double p(int i) {
		return 4.0;
	}

}
