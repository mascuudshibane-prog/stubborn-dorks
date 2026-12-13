import pytest
from stubborn_dorks import Client

def test_lottery_requires_confirmation_and_configuration():
    c=Client()
    with pytest.raises(ValueError): c.lottery.participate({})
    with pytest.raises(Exception): c.lottery.participate({},confirm=True)
    c.close()
