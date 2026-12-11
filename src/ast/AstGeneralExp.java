package ast;

import types.Type;
import types.TypeClass;
import types.TypeArray;
import types.TypeInt;

public class AstGeneralExp extends AstExp
{
	public AstType type;
	public AstExp sizeExp;   // null = "new type" (object), not-null = "new type[size]" (array)

	public AstGeneralExp(AstType type, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.type = type;
		this.sizeExp = null;
		this.line = line;
		System.out.print("====================== newExp -> NEW type\n");
	}

	public AstGeneralExp(AstType type, AstExp sizeExp, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.type = type;
		this.sizeExp = sizeExp;
		this.line = line;
		System.out.print("====================== newExp -> NEW type LBRACK exp RBRACK\n");
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		if (sizeExp == null)
		{
			// new T - object allocation; T must be a class (2.2)
			Type t = type.semantMe();
			if (!(t instanceof TypeClass))
				throw new SemanticException("new requires a class type", line);
			return t;
		}

		// new T[e] - array allocation (2.3); T is any previously declared non-void type
		Type elemType = type.semantMe();

		Type sizeType = sizeExp.semantMe();
		if (sizeType != TypeInt.getInstance())
			throw new SemanticException("array size must be of type int", line);

		if (sizeExp instanceof AstExpInt && ((AstExpInt) sizeExp).value <= 0)
			throw new SemanticException("array size constant must be greater than 0", line);

		// anonymous (name == null): not pinned to any named array type yet - matched
		// by element type only wherever it's used (see TypeArray.isAssignableFrom)
		return new TypeArray(elemType, null);
	}

	public void printMe()
	{
		System.out.print("AST NODE NEW EXP\n");
		type.printMe();
		if (sizeExp != null) sizeExp.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "NEW");
		AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);
		if (sizeExp != null) AstGraphviz.getInstance().logEdge(serialNumber, sizeExp.serialNumber);
	}
}
