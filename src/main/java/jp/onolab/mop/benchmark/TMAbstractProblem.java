package jp.onolab.mop.benchmark;


public abstract class TMAbstractProblem implements IMProblem {
	
	protected final int fDimension;
	
	protected final int fObjective;
	
	protected final int fConstraints;
	
	public TMAbstractProblem(int dimension, int objective) {
		this(dimension, objective, 0);
	}
	
	public TMAbstractProblem(int dimension, int objective, int constraints) {
		super();
		fDimension = dimension;
		fObjective = objective;
		fConstraints = constraints;
	}

	@Override
	public String getName() {
		return getClass().getSimpleName();
	}

	@Override
	public int getDimensionOfVariableSpace() {
		return fDimension;
	}

	@Override
	public int getObjective() {
		return fObjective;
	}

	@Override
	public int getConstraints() {
		return fConstraints;
	}
}
