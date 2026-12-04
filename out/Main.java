public class Main {
	public static final java.util.Scanner _in = new java.util.Scanner(System.in);	public static void main(String[] args) {
	double stepX = 0.015;
	double stepY = 0.015;
	double y = 0.65;
		while (y >= -0.65) {
	String row = "";
	double x = -1.25;
		while (x <= 1.25) {
	String topRgb = tracePixel_NUMBER_NUMBER(x, y);
	String botRgb = tracePixel_NUMBER_NUMBER(x, y - stepY);
		row = row + "\u001B[38;2;" + topRgb + "m\u001B[48;2;" + botRgb + "m▀";
		x = x + stepX;
}
		row = row + "\u001B[0m";
		System.out.println(row);
		y = y - (stepY * 2.0);
}
	return;
}
public static double length3_NUMBER_NUMBER_NUMBER(double x, double y, double z) {
	return Math.pow((Math.pow(x, 2.0) + Math.pow(y, 2.0) + Math.pow(z, 2.0)), 0.5);
}
public static double length2_NUMBER_NUMBER(double x, double y) {
	return Math.pow((Math.pow(x, 2.0) + Math.pow(y, 2.0)), 0.5);
}
public static double sdTorus_NUMBER_NUMBER_NUMBER(double px, double py, double pz) {
	double x = px;
	double y = py - 0.25;
	double z = pz - 3.0;
	double c1 = Math.cos(0.56);
	double s1 = Math.sin(0.56);
	double ry = y * c1 - z * s1;
	double rz = y * s1 + z * c1;
	double c2 = Math.cos(0.35);
	double s2 = Math.sin(0.35);
	double fx = x * c2 - ry * s2;
	double fy = x * s2 + ry * c2;
	double qx = length2_NUMBER_NUMBER(fx, rz) - 0.85;
	return length2_NUMBER_NUMBER(qx, fy) - 0.3;
}
public static double sdFloor_NUMBER_NUMBER_NUMBER(double px, double py, double pz) {
	return py + 0.85;
}
public static double minVal_NUMBER_NUMBER(double a, double b) {
		if (a < b) {
	return a;
}
 else  {
	return b;
}
}
public static double mapScene_NUMBER_NUMBER_NUMBER(double px, double py, double pz) {
	return minVal_NUMBER_NUMBER(sdTorus_NUMBER_NUMBER_NUMBER(px, py, pz), sdFloor_NUMBER_NUMBER_NUMBER(px, py, pz));
}
public static double march_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER(double roX, double roY, double roZ, double rdX, double rdY, double rdZ) {
	double t = 0.0;
	double steps = 0.0;
		while (steps < 72.0) {
	double px = roX + rdX * t;
	double py = roY + rdY * t;
	double pz = roZ + rdZ * t;
	double d = mapScene_NUMBER_NUMBER_NUMBER(px, py, pz);
		if (d < 0.0015) {
	return t;
}

		t = t + d;
		if (t > 20.0) {
	return -1.0;
}

		steps = steps + 1.0;
}
	return -1.0;
}
public static double clamp_NUMBER_NUMBER_NUMBER(double v, double lo, double hi) {
		if (v < lo) {
	return lo;
}
 else if (v > hi) {
	return hi;
}
 else  {
	return v;
}
}
public static double skyColor_NUMBER(double v) {
	double t = clamp_NUMBER_NUMBER_NUMBER(v * 0.9 + 0.35, 0.0, 1.0);
	double sr = 14.0 + 38.0 * (1.0 - t);
	double sg = 18.0 + 55.0 * (1.0 - t);
	double sb = 46.0 + 125.0 * (1.0 - t);
	double ir = 0.0;
	double ig = 0.0;
	double ib = 0.0;
		while (ir + 1.0 <= sr) {
		ir = ir + 1.0;
}
		while (ig + 1.0 <= sg) {
		ig = ig + 1.0;
}
		while (ib + 1.0 <= sb) {
		ib = ib + 1.0;
}
	return (ir * 65536.0) + (ig * 256.0) + ib;
}
public static String unpackRgb_NUMBER(double packed) {
	double r = (packed - (packed % 65536.0)) / 65536.0;
	double rem = packed % 65536.0;
	double g = (rem - (rem % 256.0)) / 256.0;
	double b = rem % 256.0;
	double ir = 0.0;
	double ig = 0.0;
	double ib = 0.0;
		while (ir + 1.0 <= r) {
		ir = ir + 1.0;
}
		while (ig + 1.0 <= g) {
		ig = ig + 1.0;
}
		while (ib + 1.0 <= b) {
		ib = ib + 1.0;
}
	return "" + ((int)ir) + ";" + ((int)ig) + ";" + ((int)ib);
}
public static double maxVal_NUMBER_NUMBER(double a, double b) {
		if (a > b) {
	return a;
}
 else  {
	return b;
}
}
public static double calcShadow_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER(double roX, double roY, double roZ, double rdX, double rdY, double rdZ) {
	double res = 1.0;
	double t = 0.03;
	double steps = 0.0;
		while (steps < 28.0) {
	double h = mapScene_NUMBER_NUMBER_NUMBER(roX + rdX * t, roY + rdY * t, roZ + rdZ * t);
		if (h < 0.001) {
	return 0.12;
}

		res = minVal_NUMBER_NUMBER(res, (12.0 * h) / t);
		t = t + clamp_NUMBER_NUMBER_NUMBER(h, 0.02, 0.35);
		steps = steps + 1.0;
}
	return clamp_NUMBER_NUMBER_NUMBER(res, 0.12, 1.0);
}
public static double shadeHit_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER(double px, double py, double pz, double rdX, double rdY, double rdZ) {
	double eps = 0.0015;
	double nx = mapScene_NUMBER_NUMBER_NUMBER(px + eps, py, pz) - mapScene_NUMBER_NUMBER_NUMBER(px - eps, py, pz);
	double ny = mapScene_NUMBER_NUMBER_NUMBER(px, py + eps, pz) - mapScene_NUMBER_NUMBER_NUMBER(px, py - eps, pz);
	double nz = mapScene_NUMBER_NUMBER_NUMBER(px, py, pz + eps) - mapScene_NUMBER_NUMBER_NUMBER(px, py, pz - eps);
	double nLen = length3_NUMBER_NUMBER_NUMBER(nx, ny, nz);
		nx = nx / nLen;
		ny = ny / nLen;
		nz = nz / nLen;
	double l1x = -0.577;
	double l1y = 0.707;
	double l1z = -0.408;
	double l2x = 0.65;
	double l2y = 0.45;
	double l2z = 0.61;
	double diff1 = maxVal_NUMBER_NUMBER(nx * l1x + ny * l1y + nz * l1z, 0.0);
	double diff2 = maxVal_NUMBER_NUMBER(nx * l2x + ny * l2y + nz * l2z, 0.0);
	double hx = l1x - rdX;
	double hy = l1y - rdY;
	double hz = l1z - rdZ;
	double hLen = length3_NUMBER_NUMBER_NUMBER(hx, hy, hz);
	double spec = Math.pow(maxVal_NUMBER_NUMBER((nx * hx + ny * hy + nz * hz) / hLen, 0.0), 32.0);
	double ndotv = clamp_NUMBER_NUMBER_NUMBER(-(nx * rdX + ny * rdY + nz * rdZ), 0.0, 1.0);
	double fresnel = Math.pow((1.0 - ndotv), 3.0);
	double shadow = calcShadow_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER(px + nx * 0.01, py + ny * 0.01, pz + nz * 0.01, l1x, l1y, l1z);
	double r = 0.0;
	double g = 0.0;
	double b = 0.0;
		if (sdTorus_NUMBER_NUMBER_NUMBER(px, py, pz) < sdFloor_NUMBER_NUMBER_NUMBER(px, py, pz)) {
	double band = 0.5 + 0.5 * Math.sin(px * 5.0 + py * 4.0 + pz * 3.0);
	double baseR = 210.0 * band + 40.0 * (1.0 - band);
	double baseG = 55.0 * band + 215.0 * (1.0 - band);
	double baseB = 195.0 * band + 250.0 * (1.0 - band);
		r = baseR * (0.2 + diff1 * 0.85 * shadow) + 40.0 * diff2 + 255.0 * spec * shadow + 140.0 * fresnel;
		g = baseG * (0.2 + diff1 * 0.85 * shadow) + 160.0 * diff2 + 255.0 * spec * shadow + 210.0 * fresnel;
		b = baseB * (0.2 + diff1 * 0.85 * shadow) + 230.0 * diff2 + 255.0 * spec * shadow + 255.0 * fresnel;
}
 else  {
	double check = Math.sin(px * Math.PI * 2.0) * Math.sin(pz * Math.PI * 2.0);
	double tile = 0.22;
		if (check > 0.0) {
		tile = 0.85;
}

	double fade = clamp_NUMBER_NUMBER_NUMBER(1.0 - (pz / 16.0), 0.0, 1.0);
	double light = (0.22 + diff1 * 0.85 * shadow) * fade;
		r = (35.0 + 175.0 * tile) * light + 18.0 * (1.0 - fade);
		g = (45.0 + 185.0 * tile) * light + 22.0 * (1.0 - fade);
		b = (75.0 + 180.0 * tile) * light + 48.0 * (1.0 - fade);
}
	double ir = 0.0;
	double ig = 0.0;
	double ib = 0.0;
	double cr = clamp_NUMBER_NUMBER_NUMBER(r, 0.0, 255.0);
	double cg = clamp_NUMBER_NUMBER_NUMBER(g, 0.0, 255.0);
	double cb = clamp_NUMBER_NUMBER_NUMBER(b, 0.0, 255.0);
		while (ir + 1.0 <= cr) {
		ir = ir + 1.0;
}
		while (ig + 1.0 <= cg) {
		ig = ig + 1.0;
}
		while (ib + 1.0 <= cb) {
		ib = ib + 1.0;
}
	return (ir * 65536.0) + (ig * 256.0) + ib;
}
public static String tracePixel_NUMBER_NUMBER(double u, double v) {
	double len = length3_NUMBER_NUMBER_NUMBER(u, v, 1.45);
	double rdX = u / len;
	double rdY = v / len;
	double rdZ = 1.45 / len;
	double dist = march_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER(0.0, 0.25, 0.0, rdX, rdY, rdZ);
		if (dist < 0.0) {
	return unpackRgb_NUMBER(skyColor_NUMBER(v));
}

	double px = rdX * dist;
	double py = 0.25 + rdY * dist;
	double pz = rdZ * dist;
	double primaryPacked = shadeHit_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER(px, py, pz, rdX, rdY, rdZ);
	double eps = 0.0015;
	double nx = mapScene_NUMBER_NUMBER_NUMBER(px + eps, py, pz) - mapScene_NUMBER_NUMBER_NUMBER(px - eps, py, pz);
	double ny = mapScene_NUMBER_NUMBER_NUMBER(px, py + eps, pz) - mapScene_NUMBER_NUMBER_NUMBER(px, py - eps, pz);
	double nz = mapScene_NUMBER_NUMBER_NUMBER(px, py, pz + eps) - mapScene_NUMBER_NUMBER_NUMBER(px, py, pz - eps);
	double nLen = length3_NUMBER_NUMBER_NUMBER(nx, ny, nz);
		nx = nx / nLen;
		ny = ny / nLen;
		nz = nz / nLen;
	double dotDN = rdX * nx + rdY * ny + rdZ * nz;
	double refX = rdX - 2.0 * dotDN * nx;
	double refY = rdY - 2.0 * dotDN * ny;
	double refZ = rdZ - 2.0 * dotDN * nz;
	double refDist = march_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER(px + nx * 0.015, py + ny * 0.015, pz + nz * 0.015, refX, refY, refZ);
	double refPacked = 0.0;
		if (refDist < 0.0) {
		refPacked = skyColor_NUMBER(refY);
}
 else  {
	double rpx = px + nx * 0.015 + refX * refDist;
	double rpy = py + ny * 0.015 + refY * refDist;
	double rpz = pz + nz * 0.015 + refZ * refDist;
		refPacked = shadeHit_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER_NUMBER(rpx, rpy, rpz, refX, refY, refZ);
}
	double reflectivity = 0.28;
		if (sdTorus_NUMBER_NUMBER_NUMBER(px, py, pz) < sdFloor_NUMBER_NUMBER_NUMBER(px, py, pz)) {
		reflectivity = 0.45;
}

	double r1 = (primaryPacked - (primaryPacked % 65536.0)) / 65536.0;
	double rem1 = primaryPacked % 65536.0;
	double g1 = (rem1 - (rem1 % 256.0)) / 256.0;
	double b1 = rem1 % 256.0;
	double r2 = (refPacked - (refPacked % 65536.0)) / 65536.0;
	double rem2 = refPacked % 65536.0;
	double g2 = (rem2 - (rem2 % 256.0)) / 256.0;
	double b2 = rem2 % 256.0;
	double finalR = r1 * (1.0 - reflectivity) + r2 * reflectivity;
	double finalG = g1 * (1.0 - reflectivity) + g2 * reflectivity;
	double finalB = b1 * (1.0 - reflectivity) + b2 * reflectivity;
	double ir = 0.0;
	double ig = 0.0;
	double ib = 0.0;
		while (ir + 1.0 <= finalR) {
		ir = ir + 1.0;
}
		while (ig + 1.0 <= finalG) {
		ig = ig + 1.0;
}
		while (ib + 1.0 <= finalB) {
		ib = ib + 1.0;
}
	return "" + ((int)ir) + ";" + ((int)ig) + ";" + ((int)ib);
}
}
