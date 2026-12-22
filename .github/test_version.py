from version import select

tags = {"0.0.2", "0.0.2-beta", "0.0.3-beta.1", "0.0.3-beta.10", "0.0.3-alpha.2"}


def test_versions():
    for bump, channel, expected in [
        ("patch", "release", "0.0.3"), ("minor", "release", "0.1.0"),
        ("major", "release", "1.0.0"), ("patch", "alpha", "0.0.3-alpha.3"),
        ("patch", "beta", "0.0.3-beta.11"), ("custom", "release", "0.2.0")
    ]:
        assert select(tags, "9.9.9", bump, channel, "0.2.0") == expected
    assert select(tags, "", "patch", "beta", retry="0.0.3-beta.1") == "0.0.3-beta.1"
    assert select({"0.9.0", "0.10.0"}, "", "patch", "release") == "0.10.1"
    for invalid in ("0.0.2", "0.0.1", "0.3", "0.4.0-rc", "1.0.0\ntag=other"):
        try:
            select(tags, "", "custom", "release", invalid)
        except ValueError:
            continue
        raise AssertionError(invalid)


if __name__ == "__main__":
    test_versions()
