package jp.onolab.mop.benchmark;

import java.util.List;

import jp.onolab.matrix2017.TCMatrix;
import jp.onolab.random2013.ICRandom;

public interface IMProblem {

	public int getDimensionOfVariableSpace();

	public int getObjective();

	public int getConstraints();

	public TCMatrix evaluate(TCMatrix x);

	public double f(int i, TCMatrix x);

	public TCMatrix getMinOfDomains();

	public TCMatrix getMaxOfDomains();

	public TCMatrix getUtopianPoint();

	public TCMatrix getNadirPoint();

	public String getName();

	public List<TCMatrix> getRandomGeneratedParetoSet(int size, ICRandom random);

	public List<TCMatrix> getRandomGeneratedParetoFront(int size, ICRandom random);

}
