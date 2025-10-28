package jp.onolab.mop.benchmark.med;

public class TMMed8 extends TMMed {

	public TMMed8(int dimension, int objective) {
		super(dimension, objective);
	}

	@Override
	protected double p(int i) {
		return 8.0;
	}

}
