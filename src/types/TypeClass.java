package types;

public class TypeClass extends Type
{
	/*********************************************************************/
	/* If this class does not extend a father class this should be null  */
	/*********************************************************************/
	public TypeClass father;
	 // null if no EXTENDS

	/**************************************************/
	/* Gather up all data members in one place        */
	/* Note that data members coming from the AST are */
	/* packed together with the class methods         */
	/**************************************************/
	public TypeClassVarDecList dataMembers; // null until the first member is added

	// Starts with no members. Caller must enter() this object into the symbol
	//  table right after construction fill it addMember() 

	public TypeClass(TypeClass father, String name)
	{
		this.name = name;
		this.father = father;
	}

	// overrides Type.isClass()
	public boolean isClass() { return true; }

	// prepend a newly-checked member (order doesn't matter: conflicts are
	// always checked against existing members before a new one is added)
	public void addMember(TypeClassVarDec m)
	{
		dataMembers = new TypeClassVarDecList(m, dataMembers);
	}

	// look up a member by name, walking up the inheritance chain
	public TypeClassVarDec findMember(String memberName)
	{
		for (TypeClass c = this; c != null; c = c.father)
		{
			for (TypeClassVarDecList l = c.dataMembers; l != null; l = l.tail)
			{
				if (l.head.name.equals(memberName)) return l.head;
			}
		}
		return null;
	}

	// look up a member declared directly in this class only
	public TypeClassVarDec ownMember(String memberName)
	{
		for (TypeClassVarDecList l = dataMembers; l != null; l = l.tail)
		{
			if (l.head.name.equals(memberName)) return l.head;
		}
		return null;
	}
	// check if this class is a subclass of another class (or the same class)
	public boolean isSubclassOf(TypeClass other)
	{
		for (TypeClass c = this; c != null; c = c.father)
		{
			if (c == other) return true;
		}
		return false;
	}

	// overrides Type.isAssignableFrom()
	public boolean isAssignableFrom(Type value)
	{
		if (value instanceof TypeNil) return true;
		if (value == this) return true;
		if (value instanceof TypeClass) return ((TypeClass) value).isSubclassOf(this);
		return false;
	}

	// overrides Type.isComparableTo()
	public boolean isComparableTo(Type other)
	{
		if (other instanceof TypeNil) return true;
		if (other == this) return true;
		if (other instanceof TypeClass)
		{
			TypeClass o = (TypeClass) other;
			return this.isSubclassOf(o) || o.isSubclassOf(this);
		}
		return false;
	}
}
