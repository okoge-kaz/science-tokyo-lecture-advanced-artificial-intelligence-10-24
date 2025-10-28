package jp.onolab.mop.benchmark.med;

public class TMMed2 extends TMMed {

	public TMMed2(int dimension, int objective) {
		super(dimension, objective);
	}

	@Override
	protected double p(int i) {
		return 2.0;
	}

}
