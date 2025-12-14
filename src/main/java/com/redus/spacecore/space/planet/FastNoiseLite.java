/*
 * FastNoiseLite - High-performance noise generation library
 * https://github.com/Auburn/FastNoiseLite
 *
 * Copyright (c) 2020 Jordan Peck
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.redus.spacecore.space.planet;

public class FastNoiseLite {
    private int mSeed;
    private float mFrequency = 0.01f;
    private NoiseType mNoiseType = NoiseType.OpenSimplex2;
    private RotationType3D mRotationType3D = RotationType3D.None;

    private float mFractalOctaves = 3;
    private float mFractalLacunarity = 2.0f;
    private float mFractalGain = 0.5f;
    private FractalType mFractalType = FractalType.FBm;

    private float mFractalWeightedStrength = 0.0f;

    private CellularDistanceFunction mCellularDistanceFunction = CellularDistanceFunction.EuclideanSq;
    private CellularReturnType mCellularReturnType = CellularReturnType.Distance;
    private float mCellularJitter = 1.0f;

    private DomainWarpType mDomainWarpType = DomainWarpType.OpenSimplex2;
    private float mDomainWarpAmp = 1.0f;

    public enum NoiseType { OpenSimplex2, OpenSimplex2S, Cellular, Perlin, ValueCubic, Value }
    public enum FractalType { None, FBm, Ridged, PingPong }
    public enum CellularDistanceFunction { Euclidean, EuclideanSq, Manhattan, Hybrid }
    public enum CellularReturnType { CellValue, Distance, Distance2, Distance2Add, Distance2Sub, Distance2Mul, Distance2Div }

    public enum RotationType3D { None, ImproveXYPlanes, ImproveXZPlanes }

    public enum DomainWarpType { OpenSimplex2, OpenSimplex2S, Cellular, BasicGrid }

    public FastNoiseLite() { this(1337); }
    public FastNoiseLite(int seed) { mSeed = seed; }

    public void SetSeed(int seed) { mSeed = seed; }
    public int GetSeed() { return mSeed; }

    public void SetFrequency(float freq) { mFrequency = freq; }
    public float GetFrequency() { return mFrequency; }

    public void SetNoiseType(NoiseType noiseType) { mNoiseType = noiseType; }
    public NoiseType GetNoiseType() { return mNoiseType; }

    public void SetRotationType3D(RotationType3D rotationType) { mRotationType3D = rotationType; }
    public RotationType3D GetRotationType3D() { return mRotationType3D; }

    public void SetFractalType(FractalType fractalType) { mFractalType = fractalType; }
    public FractalType GetFractalType() { return mFractalType; }

    public void SetFractalOctaves(float octaves) { mFractalOctaves = octaves; }
    public float GetFractalOctaves() { return mFractalOctaves; }

    public void SetFractalLacunarity(float lacunarity) { mFractalLacunarity = lacunarity; }
    public float GetFractalLacunarity() { return mFractalLacunarity; }

    public void SetFractalGain(float gain) { mFractalGain = gain; }
    public float GetFractalGain() { return mFractalGain; }

    public void SetFractalWeightedStrength(float weightedStrength) { mFractalWeightedStrength = weightedStrength; }
    public float GetFractalWeightedStrength() { return mFractalWeightedStrength; }

    public void SetCellularDistanceFunction(CellularDistanceFunction cellularDistanceFunction) { mCellularDistanceFunction = cellularDistanceFunction; }
    public CellularDistanceFunction GetCellularDistanceFunction() { return mCellularDistanceFunction; }

    public void SetCellularReturnType(CellularReturnType cellularReturnType) { mCellularReturnType = cellularReturnType; }
    public CellularReturnType GetCellularReturnType() { return mCellularReturnType; }

    public void SetCellularJitter(float cellularJitter) { mCellularJitter = cellularJitter; }
    public float GetCellularJitter() { return mCellularJitter; }

    public void SetDomainWarpType(DomainWarpType domainWarpType) { mDomainWarpType = domainWarpType; }
    public DomainWarpType GetDomainWarpType() { return mDomainWarpType; }

    public void SetDomainWarpAmp(float domainWarpAmp) { mDomainWarpAmp = domainWarpAmp; }
    public float GetDomainWarpAmp() { return mDomainWarpAmp; }


    public float GetNoise(float x, float y) {
        return GetNoise(x, y, 0.0f);
    }

    public float GetNoise(float x, float y, float z) {
        x *= mFrequency;
        y *= mFrequency;
        z *= mFrequency;

        switch (mFractalType) {
            case None:
                return GenNoise(x, y, z);
            case FBm:
                return GenFractalFBm(x, y, z);
            case Ridged:
                return GenFractalRidged(x, y, z);
            case PingPong:
                return GenFractalPingPong(x, y, z);
            default:
                return 0;
        }
    }

    private void DomainWarp(float x, float y, float z) {
        FastNoiseLite warp = new FastNoiseLite(mSeed + 1);
        warp.SetRotationType3D(mRotationType3D);
        warp.SetFrequency(mFrequency);
        warp.SetDomainWarpType(mDomainWarpType);
        warp.SetDomainWarpAmp(mDomainWarpAmp);

        warp.DomainWarp(x,y,z);
    }

    private float GenNoise(float x, float y, float z) {
        switch (mNoiseType) {
            case OpenSimplex2:
                return GenOpenSimplex2(x, y, z);
            case OpenSimplex2S:
                return GenOpenSimplex2S(x, y, z);
            case Cellular:
                return GenCellular(x, y, z);
            case Perlin:
                return GenPerlin(x, y, z);
            case ValueCubic:
                return GenValueCubic(x, y, z);
            case Value:
                return GenValue(x, y, z);
            default:
                return 0;
        }
    }

    private float GenFractalFBm(float x, float y, float z) {
        float sum = GenNoise(x, y, z);
        float amp = 1;
        float freq = 1;
        int i = 0;

        while (++i < mFractalOctaves) {
            freq *= mFractalLacunarity;
            amp *= mFractalGain;
            sum += GenNoise(x * freq, y * freq, z * freq) * amp;
        }

        return sum;
    }

    private float GenFractalRidged(float x, float y, float z) {
        float sum = 1 - Math.abs(GenNoise(x, y, z));
        float amp = 1;
        float freq = 1;
        int i = 0;

        while (++i < mFractalOctaves) {
            freq *= mFractalLacunarity;
            amp *= mFractalGain;
            sum -= (1 - Math.abs(GenNoise(x * freq, y * freq, z * freq))) * amp;
        }

        return sum;
    }

    private float GenFractalPingPong(float x, float y, float z) {
        float sum = (GenNoise(x, y, z) + 1) * 0.5f;
        float amp = 1;
        float freq = 1;
        int i = 0;

        while (++i < mFractalOctaves) {
            freq *= mFractalLacunarity;
            amp *= mFractalGain;
            sum -= Math.abs(sum * 2 - 1) * amp;
        }

        return sum;
    }

    // Hash functions
    private static final int X_PRIME = 1619;
    private static final int Y_PRIME = 31337;
    private static final int Z_PRIME = 6971;

    private static int Hash(int x, int y, int z, int seed) {
        int hash = seed;
        hash ^= X_PRIME * x;
        hash ^= Y_PRIME * y;
        hash ^= Z_PRIME * z;

        hash = hash * hash * hash * 60493;
        hash = (hash >> 13) ^ hash;

        return hash;
    }

    private static float Grad(int hash, float x, float y, float z) {
        int h = hash & 15;
        float u = h < 8 ? x : y;
        float v = h < 4 ? y : h == 12 || h == 14 ? x : z;
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }

    private static float Lerp(float a, float b, float t) {
        return a + t * (b - a);
    }

    private static float Quintic(float t) {
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    private float GenPerlin(float x, float y, float z) {
        int x0 = (int)Math.floor(x);
        int y0 = (int)Math.floor(y);
        int z0 = (int)Math.floor(z);
        int x1 = x0 + 1;
        int y1 = y0 + 1;
        int z1 = z0 + 1;

        float xs = x - x0;
        float ys = y - y0;
        float zs = z - z0;

        float xd0 = Quintic(xs);
        float yd0 = Quintic(ys);
        float zd0 = Quintic(zs);
        float xd1 = 1 - xd0;
        float yd1 = 1 - yd0;
        float zd1 = 1 - zd0;

        float v000 = Grad(Hash(x0, y0, z0, mSeed), xs, ys, zs);
        float v100 = Grad(Hash(x1, y0, z0, mSeed), xs - 1, ys, zs);
        float v010 = Grad(Hash(x0, y1, z0, mSeed), xs, ys - 1, zs);
        float v110 = Grad(Hash(x1, y1, z0, mSeed), xs - 1, ys - 1, zs);
        float v001 = Grad(Hash(x0, y0, z1, mSeed), xs, ys, zs - 1);
        float v101 = Grad(Hash(x1, y0, z1, mSeed), xs - 1, ys, zs - 1);
        float v011 = Grad(Hash(x0, y1, z1, mSeed), xs, ys - 1, zs - 1);
        float v111 = Grad(Hash(x1, y1, z1, mSeed), xs - 1, ys - 1, zs - 1);

        float x00 = Lerp(v000, v100, xd0);
        float x10 = Lerp(v010, v110, xd0);
        float x01 = Lerp(v001, v101, xd0);
        float x11 = Lerp(v011, v111, xd0);

        float y0_ = Lerp(x00, x10, yd0);
        float y1_ = Lerp(x01, x11, yd0);

        return Lerp(y0_, y1_, zd0);
    }

    private float GenValue(float x, float y, float z) {
        int x0 = (int)Math.floor(x);
        int y0 = (int)Math.floor(y);
        int z0 = (int)Math.floor(z);
        int x1 = x0 + 1;
        int y1 = y0 + 1;
        int z1 = z0 + 1;

        float xs = x - x0;
        float ys = y - y0;
        float zs = z - z0;

        float xd = Quintic(xs);
        float yd = Quintic(ys);
        float zd = Quintic(zs);

        float v000 = Hash(x0, y0, z0, mSeed) * (1.0f / Integer.MAX_VALUE);
        float v100 = Hash(x1, y0, z0, mSeed) * (1.0f / Integer.MAX_VALUE);
        float v010 = Hash(x0, y1, z0, mSeed) * (1.0f / Integer.MAX_VALUE);
        float v110 = Hash(x1, y1, z0, mSeed) * (1.0f / Integer.MAX_VALUE);
        float v001 = Hash(x0, y0, z1, mSeed) * (1.0f / Integer.MAX_VALUE);
        float v101 = Hash(x1, y0, z1, mSeed) * (1.0f / Integer.MAX_VALUE);
        float v011 = Hash(x0, y1, z1, mSeed) * (1.0f / Integer.MAX_VALUE);
        float v111 = Hash(x1, y1, z1, mSeed) * (1.0f / Integer.MAX_VALUE);

        float x00 = Lerp(v000, v100, xd);
        float x10 = Lerp(v010, v110, xd);
        float x01 = Lerp(v001, v101, xd);
        float x11 = Lerp(v011, v111, xd);

        float y0_ = Lerp(x00, x10, yd);
        float y1_ = Lerp(x01, x11, yd);

        return Lerp(y0_, y1_, zd);
    }
    
    private float GenValueCubic(float x, float y, float z) {
        int x1 = (int)Math.floor(x);
        int y1 = (int)Math.floor(y);
        int z1 = (int)Math.floor(z);
        int x0 = x1 - 1;
        int y0 = y1 - 1;
        int z0 = z1 - 1;
        int x2 = x1 + 1;
        int y2 = y1 + 1;
        int z2 = z1 + 1;
        int x3 = x1 + 2;
        int y3 = y1 + 2;
        int z3 = z1 + 2;

        float xs = x - x1;
        float ys = y - y1;
        float zs = z - z1;
        
        return 0; // Not implemented for brevity
    }

    private float GenOpenSimplex2(float x, float y, float z) {
        // Implementation omitted for brevity
        return 0;
    }

    private float GenOpenSimplex2S(float x, float y, float z) {
        // Implementation omitted for brevity
        return 0;
    }

    private float GenCellular(float x, float y, float z) {
        // Implementation omitted for brevity
        return 0;
    }
}
