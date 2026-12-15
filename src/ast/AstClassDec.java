package ast;

import types.Type;
import types.TypeClass;
import types.TypeClassVarDecList;
import symboltable.SymbolTable;

public class AstClassDec extends AstDec
{
	public String name;
	public String parentName;   // nullable — null means no EXTENDS
	public AstCfieldList fields;

	// the class currently being checked, if any node is inside a class body (field/method)
	// null in global scope or inside a free function. 
	public static TypeClass currentClass = null;

	public AstClassDec(String name, AstCfieldList fields, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.name = name;
		this.parentName = null;
		this.fields = fields;
		this.line = line;
		System.out.print("====================== classDec -> CLASS ID LBRACE cfieldList RBRACE\n");
	}

	public AstClassDec(String name, String parentName, AstCfieldList fields, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.name = name;
		this.parentName = parentName;
		this.fields = fields;
		this.line = line;
		System.out.print("====================== classDec -> CLASS ID EXTENDS ID LBRACE cfieldList RBRACE\n");
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		// reject duplicate class name (at all scopes)
		if (SymbolTable.getInstance().isDeclaredInCurrentScope(name))
			throw new SemanticException("name already declared: " + name, line);

		// resolve the superclass, if any - must already exist and be a class.
		TypeClass parentType = null;
		if (parentName != null)
		{
			Type p = SymbolTable.getInstance().resolveTypeName(parentName);
			if (!(p instanceof TypeClass))
				throw new SemanticException("undefined superclass: " + parentName, line);
			parentType = (TypeClass) p;
		}

		TypeClass classType = new TypeClass(parentType, name);
		
		// enterType(), not enter() - a class name is a real type.
		SymbolTable.getInstance().enterType(name, classType);

		SymbolTable.getInstance().beginScope();
		// pre-populate inherited fields/methods so method bodies resolve them by bare
		// name - enterMember so resolveTypeName can still skip past a name collision
		for (TypeClass anc = parentType; anc != null; anc = anc.father)
			for (TypeClassVarDecList l = anc.dataMembers; l != null; l = l.tail)
				SymbolTable.getInstance().enterMember(l.head.name, l.head.t);

		TypeClass prevClass = currentClass;
		currentClass = classType;

		fields.semantMe();   // single pass, in order

		currentClass = prevClass;

		SymbolTable.getInstance().endScope();

		return null;
	}

	public void printMe()
	{
		System.out.format("AST NODE CLASS DEC( %s )\n", name);

		fields.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, String.format("CLASS\nDEC\n(%s)", name));
		AstGraphviz.getInstance().logEdge(serialNumber, fields.serialNumber);
	}
}
