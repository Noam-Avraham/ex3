package ast;

import types.Type;
import types.TypeArray;
import types.TypeVoid;
import symboltable.SymbolTable;

public class AstArray extends AstDec
{
	public String name;
	public AstType elementType;

	public AstArray(String name, AstType elementType, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.name = name;
		this.elementType = elementType;
		this.line = line;
		System.out.print("====================== arrayTypedef -> ARRAY ID EQ type LBRACK RBRACK SEMICOLON\n");
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		// reject duplicate because array defs only allowed in global scope
		if (SymbolTable.getInstance().isDeclaredInCurrentScope(name))
			throw new SemanticException("name already declared: " + name, line);

		Type elemType = elementType.semantMe();

		// array cant defined with void type
		if (elemType == TypeVoid.getInstance())
			throw new SemanticException("array element type cannot be void: " + name, line);

		TypeArray arrayType = new TypeArray(elemType, name);
		// enterType(), not enter() - an array name is a real type, resolvable via AstTypeId
		SymbolTable.getInstance().enterType(name, arrayType);
		return null;
	}

	public void printMe()
	{
		System.out.format("AST NODE ARRAY TYPEDEF( %s )\n", name);
		elementType.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, String.format("ARRAY\nTYPEDEF\n(%s)", name));
		AstGraphviz.getInstance().logEdge(serialNumber, elementType.serialNumber);
	}
}
