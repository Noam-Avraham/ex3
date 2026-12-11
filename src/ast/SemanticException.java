package ast;

/*****************************************************************/
/* Thrown by any semantMe() implementation when it finds a       */
/* semantic error. Carries the line of the offending construct, */
/* so Main can report ERROR(line) the same way it does for       */
/* syntax errors.                                                */
/*****************************************************************/
public class SemanticException extends RuntimeException
{
	public int line;

	public SemanticException(String message, int line)
	{
		super(message);
		this.line = line;
	}
}
