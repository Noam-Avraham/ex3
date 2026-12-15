package ast;

import types.Type;
import types.TypeVoid;
import symboltable.SymbolTable;

public class AstParam extends AstNode
{
	public AstType type;
	public String name;

	public AstParam(AstType type, String name, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.type = type;
		this.name = name;
		this.line = line;
		System.out.print("====================== param -> type ID\n");
	}

	// overrides AstNode.semantMe() - only a fallback; AstParamList calls semantMe(Type) instead
	// (see semantMe(Type) below for why)
	public Type semantMe()
	{
		return semantMe(type.semantMe());
	}

	// same check as semantMe(), but takes the type AstFuncDec already resolved for the
	// signature instead of resolving it again here. Resolving it a second time, after the
	// function/method's own name is entered into scope, could wrongly shadow a class/array
	// name that's also one of this function's param types (e.g. void A(A a) in a class
	// that also has a method/field named A) - using the already-resolved type avoids that
	public Type semantMe(Type t)
	{
		// duplicate check only params aren't class members
		if (SymbolTable.getInstance().isDeclaredInCurrentScope(name))
			throw new SemanticException("name already declared: " + name, line);

		if (t == TypeVoid.getInstance())
			throw new SemanticException("parameter cannot be declared void: " + name, line);

		SymbolTable.getInstance().enter(name, t);
		return null;
	}

	public void printMe()
	{
		System.out.format("AST NODE PARAM( %s )\n", name);
		type.printMe();
		AstGraphviz.getInstance().logNode(serialNumber, String.format("PARAM\n(%s)", name));
		AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);
	}
}
