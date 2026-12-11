package types;

public class TypeFunction extends Type
{
	/***********************************/
	/* The return type of the function */
	/***********************************/
	public Type returnType;

	/*************************/
	/* types of input params */
	/*************************/
	public TypeList params;
	
	/****************/
	/* CTROR(S) ... */
	/****************/
	public TypeFunction(Type returnType, String name, TypeList params)
	{
		this.name = name;
		this.returnType = returnType;
		this.params = params;
	}

	// for overiding exact match of return type and param types in order.
	public boolean sameSignature(TypeFunction other)
	{
		if (this.returnType != other.returnType) return false;

		TypeList a = this.params;
		TypeList b = other.params;
		// check that the two lists are the same length and contain the same types in order
		while (a != null && b != null)
		{
			if (a.head != b.head) return false;
			a = a.tail;
			b = b.tail;
		}
		return a == null && b == null;
	}
}
