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

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		// duplicate check only params aren't class members
		if (SymbolTable.getInstance().isDeclaredInCurrentScope(name))
			throw new SemanticException("name already declared: " + name, line);

		Type t = type.semantMe();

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
