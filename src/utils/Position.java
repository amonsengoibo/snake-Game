package utils;

public class Position implements Comparable<Position>{

	private int x;
	private int y;
	private int cout_distance;

	public Position(int x, int y) {
		
		this.x = x;
		this.y = y;
		
	}
	
	@Override
    public int compareTo(Position autre) {
        return Integer.compare(this.cout_distance, autre.cout_distance);
    }
	
	public int getX() {
		return x;
	}

	public void setX(int x) {
		this.x = x;
	}

	public int getY() {
		return y;
	}

	public void setY(int y) {
		this.y = y;
	}
	public boolean equals(Position pos){
		return this.x == pos.x && this.y == pos.y;
	}
}
