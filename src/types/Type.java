package types;

public abstract class Type
{
	/******************************/
	/*  Every type has a name ... */
	/******************************/
	public String name;

	/*************/
	/* isClass() */
	/*************/
	public boolean isClass(){ return false;}

	/*************/
	/* isArray() */
	/*************/
	public boolean isArray(){ return false;}

	// can a value of type can be assigned to a variable of this type? 
	public boolean isAssignableFrom(Type value)
	{
		return this == value;
	}

	// check if this type is comparable to another type 
	public boolean isComparableTo(Type other)
	{
		return this == other;
	}
}
